package com.dumva.examsubeval.application;

import com.dumva.examsubeval.application.dto.debug.DebugEvaluationResult;
import com.dumva.examsubeval.application.dto.debug.DebugSolutionCommand;
import com.dumva.examsubeval.application.dto.debug.DebugExecutionBundle;
import com.dumva.examsubeval.application.dto.submission.SubmitDebugCommand;
import com.dumva.examsubeval.application.util.TestCaseParser;
import com.dumva.examsubeval.domain.entity.mongo.CandidateSubmissionData;
import com.dumva.examsubeval.domain.repository.CandidateSubmissionDataRepository;
import com.dumva.examsubeval.infrastructure.examploblem.ProblemClient;
import com.dumva.examsubeval.infrastructure.executor.BaseExecutor;
import com.dumva.examsubeval.infrastructure.executor.ExecutorFactory;
import com.dumva.examsubeval.infrastructure.executor.response.CodeExecutorResponse;
import com.dumva.examsubeval.presentation.dto.debug.DebugErrorResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DebugService {
    private final CandidateSubmissionDataRepository candidateSubmissionDataRepository;
    private final SseJobProcessService sseJobProcessService;
    private final ProblemClient problemClient;
    private final ExecutorFactory executorFactory;

    /**
     * 디버깅 문제 제출
     */
    @Transactional
    public CompletableFuture<DebugEvaluationResult> submitDebug(SubmitDebugCommand command) {
        log.info("Submitting debug - examId: {}, candidateId: {}, problemId: {}, jobId: {}",
                command.getExamId(), command.getCandidateId(), command.getProblemId(), command.getJobId());

        // 1. 제출 기록 생성
        CandidateSubmissionData submission = createSubmission(command);

        // 2. 문제 솔루션 가져오기
        DebugSolutionCommand solution = DebugSolutionCommand.from(problemClient.getDebugProblem(command.getProblemId()));
        log.info("[디버깅 솔루션] {}", solution);

        // 3. 실행기 선택
        BaseExecutor<DebugExecutionBundle> executor = executorFactory.getExecutor(command.getLanguage(), DebugExecutionBundle.class);
        log.info("[EXECUTOR 선택] {}", executor.getClass().getSimpleName());

        // 4. 테스트 케이스 병렬 실행
        ExecutorService exec = Executors.newCachedThreadPool();
        List<CompletableFuture<DebugEvaluationResult>> futures = runAllTestCases(
                command, solution, executor, exec);

        // 5. 모든 테스트 케이스 완료 후 결과 병합
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> mergeResults(futures, solution))
                .whenComplete((result, throwable) -> {
                    exec.shutdown();
                    sendSse(command.getJobId(), result.toUserView(), throwable);
                    submission.updateGradingResult(result.toEntity());
                    candidateSubmissionDataRepository.save(submission);
                });

    }

    private CandidateSubmissionData createSubmission(SubmitDebugCommand command) {
        int submissionNumber = getNextSubmissionNumber(
                command.getExamId(),
                command.getCandidateId(),
                command.getProblemId()
        );

        CandidateSubmissionData submission = command.toEntity(submissionNumber);
        candidateSubmissionDataRepository.save(submission);

        log.info("Debug submitted - submissionId: {}, submissionNumber: {}",
                submission.getId(), submissionNumber);

        return submission;
    }

    private List<CompletableFuture<DebugEvaluationResult>> runAllTestCases(
            SubmitDebugCommand command,
            DebugSolutionCommand solution,
            BaseExecutor<DebugExecutionBundle> executor,
            ExecutorService exec
    ) {
        String jobId = command.getJobId();
        return solution.data().stream()
                .map(data -> toFuture(command, data.input(), data.output(), data.isHidden(), executor, jobId, exec))
                .toList();
    }

    private CompletableFuture<DebugEvaluationResult> toFuture(
            SubmitDebugCommand command,
            String input,
            String output,
            boolean hidden,
            BaseExecutor<DebugExecutionBundle> executor,
            String jobId,
            ExecutorService exec
    ) {
        return CompletableFuture.supplyAsync(() -> runSingleCase(command, input, output, hidden, executor, jobId), exec);
    }


    private DebugEvaluationResult runSingleCase(
            SubmitDebugCommand command,
            String input,
            String output,
            boolean hidden,
            BaseExecutor<DebugExecutionBundle> executor,
            String jobId
    ) {
        DebugExecutionBundle bundle = DebugExecutionBundle.from(command, input, output);
        CodeExecutorResponse executeLog = executor.execute(bundle);
        log.info("[채점 로그] {}", executeLog);

        if (executeLog.exitCode() == 124) {
            String stderr = "실행시간 초과: " + executeLog.executionTimeMs();
            throw new RuntimeException(new DebugErrorResult(
                    executeLog.exitCode(),
                    executeLog.executionTimeMs(),
                    stderr
            ).toString());
        }

        if (executeLog.exitCode() != 0) {
            String stderr = TestCaseParser.parseStderr(executeLog.stderr());
            throw new RuntimeException(new DebugErrorResult(
                    executeLog.exitCode(),
                    executeLog.executionTimeMs(),
                    stderr
            ).toString());
        }

        DebugEvaluationResult.TestCaseResult testCase =
                TestCaseParser.parseTestCase(executeLog.stdout(), input, output, hidden);
        log.info("[채점 결과]: {}", testCase);

        if (!hidden) {
            sseJobProcessService.send(jobId, "case", testCase);
        }

        return DebugEvaluationResult.perCase(testCase);
    }

    private DebugEvaluationResult mergeResults(
            List<CompletableFuture<DebugEvaluationResult>> futures,
            DebugSolutionCommand solution
    ) {
        List<DebugEvaluationResult> results = futures.stream()
                .map(CompletableFuture::join)
                .toList();

        if (results.isEmpty()) return DebugEvaluationResult.empty();

        boolean allPassed = results.stream().allMatch(DebugEvaluationResult::passed);
        boolean partialPassed = results.stream()
                .flatMap(r -> r.testCases().stream())
                .noneMatch(tc -> !tc.hidden() && !tc.passed());
        int totalCount = results.stream().mapToInt(DebugEvaluationResult::testTotalCount).sum();
        int passedCount = results.stream().mapToInt(DebugEvaluationResult::testPassedCount).sum();
        int totalTime = results.stream().mapToInt(DebugEvaluationResult::totalExecutionTimeMs).sum();
        int totalMemory = results.stream().mapToInt(DebugEvaluationResult::totalMemoryUsedMb).sum();

        List<DebugEvaluationResult.TestCaseResult> mergedCases = results.stream()
                .map(DebugEvaluationResult::testCases)
                .flatMap(List::stream)
                .toList();

        return new DebugEvaluationResult(
                partialPassed,
                allPassed,
                totalCount,
                passedCount,
                solution.timeoutMs(),
                totalTime,
                solution.memoryLimitMb(),
                totalMemory,
                mergedCases
        );
    }

    private void sendSse(String jobId, DebugEvaluationResult result, Throwable throwable) {
        if (throwable != null) {
            log.error("Debug submission failed: {}", throwable.getMessage(), throwable);
            sseJobProcessService.send(jobId, "error", throwable.getMessage());
        } else {
            sseJobProcessService.send(jobId, "complete", result);
        }
        sseJobProcessService.complete(jobId);
    }


    /**
     * 다음 제출 번호 계산
     * 해당 응시자의 해당 문제에 대한 기존 제출 개수 + 1
     */
    private int getNextSubmissionNumber(Long examId, Long candidateId, Long problemId) {
        return candidateSubmissionDataRepository
                .findFirstByExamIdAndCandidateIdAndProblemIdOrderBySubmissionNumberDesc(
                        examId, candidateId, problemId
                )
                .map(submission -> submission.getSubmissionNumber() + 1)
                .orElse(1);
    }
}
