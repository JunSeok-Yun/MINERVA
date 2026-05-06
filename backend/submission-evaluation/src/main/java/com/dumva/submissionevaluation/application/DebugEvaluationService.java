package com.dumva.submissionevaluation.application;

import com.dumva.submissionevaluation.application.dto.debug.DebugErrorResult;
import com.dumva.submissionevaluation.application.dto.debug.DebugEvaluationResult;
import com.dumva.submissionevaluation.application.dto.debug.DebugSolutionCommand;
import com.dumva.submissionevaluation.application.dto.debug.UserDebugCommand;
import com.dumva.submissionevaluation.application.util.TestCaseParser;
import com.dumva.submissionevaluation.domain.TestType;
import com.dumva.submissionevaluation.domain.entity.DebugResult;
import com.dumva.submissionevaluation.domain.entity.Submission;
import com.dumva.submissionevaluation.domain.entity.mongo.SubmissionData;
import com.dumva.submissionevaluation.domain.repository.DebugResultRepository;
import com.dumva.submissionevaluation.infrastructure.executor.BaseExecutor;
import com.dumva.submissionevaluation.infrastructure.executor.ExecutorFactory;
import com.dumva.submissionevaluation.infrastructure.executor.dto.CodeExecutorResponse;
import com.dumva.submissionevaluation.infrastructure.problem.ProblemClient;
import com.dumva.submissionevaluation.infrastructure.redis.SubmissionNumberGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Service
public class DebugEvaluationService extends AbstractEvaluationService<DebugEvaluationResult, UserDebugCommand> {
    private final DebugResultRepository debugResultRepository;
    private final SseJobProcessService sseJobProcessService;
    private final ExecutorFactory executorFactory;
    private final ProblemClient problemClient;

    public DebugEvaluationService(
            SubmissionNumberGenerator submissionNumberGenerator,
            SubmissionService submissionService,
            DebugResultRepository debugResultRepository,
            ExecutorFactory executorFactory,
            ProblemClient problemClient,
            SseJobProcessService sseJobProcessService
    ) {
        super(submissionNumberGenerator, submissionService);
        this.debugResultRepository = debugResultRepository;
        this.executorFactory = executorFactory;
        this.problemClient = problemClient;
        this.sseJobProcessService = sseJobProcessService;
    }

    @Override
    protected CompletableFuture<DebugEvaluationResult> doEvaluate(Long submissionId, Long problemId, UserDebugCommand request) {
        // 1️. 테스트 입출력 가져오기
        DebugSolutionCommand solutionCommand = DebugSolutionCommand.from(problemClient.getDebugSolution(problemId));
        log.info("[디버깅 솔루션] {}", solutionCommand);

        BaseExecutor<UserDebugCommand> executor = executorFactory.getExecutor(request.language(), UserDebugCommand.class);
        log.info("[EXECUTOR 선택] {}", executor.getClass().getSimpleName());

        // 2️. 각 테스트 케이스별 CompletableFuture 생성
        String jobId = request.jobId();
        try (ExecutorService exec = Executors.newCachedThreadPool()) {
            List<CompletableFuture<DebugEvaluationResult>> futures = solutionCommand.data().stream()
                .map(data -> CompletableFuture.supplyAsync(() -> {
                    CodeExecutorResponse executeLog = executor.execute(request.withInput(data.input()));
                    log.info("[채점 로그] {}", executeLog);

                    if (executeLog.exitCode() == 124) {
                        String stderr = "실행시간 초과: " + executeLog.executionTimeMs();
                        throw new RuntimeException(new DebugErrorResult(executeLog.exitCode(), executeLog.executionTimeMs(), stderr).toString());
                    }

                    if (executeLog.exitCode() != 0) {
                        String stderr = TestCaseParser.parseStderr(executeLog.stderr());
                        throw new RuntimeException(new DebugErrorResult(executeLog.exitCode(), executeLog.executionTimeMs(), stderr).toString());
                    }

                    DebugEvaluationResult.TestCaseResult testCaseResult =
                            TestCaseParser.parseTestCase(executeLog.stdout(), data.input(), data.output(), data.isHidden());
                    log.info("[채점 결과]: {}", testCaseResult);
                    // SSE로 각 테스트 케이스 전송
                    if (!data.isHidden()) {
                        sseJobProcessService.send(jobId, "case", testCaseResult);
                    }
                    // 각 테스트 케이스를 DebugEvaluationResult 하나로 감싸서 반환
                    return DebugEvaluationResult.perCase(testCaseResult);
                }, exec))
                .toList();

            // 3️. 모든 CompletableFuture 완료 후 결과 합치기
            return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> {
                    List<DebugEvaluationResult> results = futures.stream()
                            .map(CompletableFuture::join)
                            .toList();

                    if (results.isEmpty()) return DebugEvaluationResult.empty();

                    boolean allPassed = results.stream().allMatch(DebugEvaluationResult::passed);
                    int totalCount = results.stream().mapToInt(DebugEvaluationResult::testTotalCount).sum();
                    int passedCount = results.stream().mapToInt(DebugEvaluationResult::testPassedCount).sum();
                    int totalTime = results.stream().mapToInt(DebugEvaluationResult::totalExecutionTimeMs).sum();
                    int totalMemory = results.stream().mapToInt(DebugEvaluationResult::totalMemoryUsedMb).sum();

                    // TestCaseResult 합치기
                    List<DebugEvaluationResult.TestCaseResult> mergedCases = results.stream()
                            .map(result -> {
                                List<DebugEvaluationResult.TestCaseResult> cases = result.testCases();
                                if (cases == null) return List.<DebugEvaluationResult.TestCaseResult>of();
                                return cases;
                            })
                            .reduce(DebugEvaluationResult::merge)
                            .orElse(List.of());

                    DebugEvaluationResult finalResult = new DebugEvaluationResult(
                            allPassed,
                            totalCount,
                            passedCount,
                            solutionCommand.timeoutMs(),
                            totalTime,
                            solutionCommand.memoryLimitMb(),
                            totalMemory,
                            mergedCases
                    );
                    sseJobProcessService.send(jobId, "complete", finalResult.toUserView());
                    sseJobProcessService.complete(jobId);
                    return finalResult;
                });
        }
    }

    @Override
    protected SubmissionData createSubmissionData(Long problemId, Long userId, UserDebugCommand request) {
        return SubmissionData.builder()
                .problemId(problemId)
                .userId(userId)
                .testType(TestType.DEBUG)
                .files(request.toFileEntity())
                .language(request.language())
                .entryPoint(request.entryPoint())
                .build();
    }

    @Override
    protected void saveEvaluationResult(
            Long submissionId,
            String submissionDataId,
            Long problemId,
            Long userId,
            String userNickname,
            DebugEvaluationResult evaluationResult)
    {
        Submission submission = submissionService.saveSubmission(
                submissionId,
                submissionDataId,
                problemId,
                userId,
                userNickname,
                TestType.DEBUG,
                evaluationResult.passed()
                        ? Submission.EvaluationResult.PASS
                        : Submission.EvaluationResult.FAIL
        );

        DebugResult result = DebugResult.create(submission);
        result.recordTestResult(evaluationResult.testTotalCount(), evaluationResult.testPassedCount());
        result.recordExecution(evaluationResult.timeoutMs(), evaluationResult.totalExecutionTimeMs());
        result.recordExecution(evaluationResult.memoryLimitMb(), evaluationResult.totalMemoryUsedMb());
        debugResultRepository.save(result);

    }
}
