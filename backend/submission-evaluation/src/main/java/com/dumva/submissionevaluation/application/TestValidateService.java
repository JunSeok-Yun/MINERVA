package com.dumva.submissionevaluation.application;

import com.dumva.submissionevaluation.application.dto.assignment.AssignmentEvaluationCommand;
import com.dumva.submissionevaluation.application.dto.assignment.AssignmentEvaluationResult;
import com.dumva.submissionevaluation.application.dto.assignment.UserAssignmentCommand;
import com.dumva.submissionevaluation.application.dto.debug.DebugEvaluationResult;
import com.dumva.submissionevaluation.application.dto.debug.DebugValidateCommand;
import com.dumva.submissionevaluation.application.dto.debug.UserDebugCommand;
import com.dumva.submissionevaluation.application.util.TestCaseParser;
import com.dumva.submissionevaluation.infrastructure.executor.BaseExecutor;
import com.dumva.submissionevaluation.infrastructure.executor.ExecutorFactory;
import com.dumva.submissionevaluation.infrastructure.executor.dto.CodeExecutorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TestValidateService {
    private final ExecutorFactory executorFactory;

    public CompletableFuture<AssignmentEvaluationResult> validateAssignment(UserAssignmentCommand request) {
        AssignmentEvaluationCommand evaluationCommand = AssignmentEvaluationCommand.from(request);
        BaseExecutor<AssignmentEvaluationCommand> executor = executorFactory.getExecutor("spring", AssignmentEvaluationCommand.class);
        ExecutorService exec = Executors.newCachedThreadPool();
        return CompletableFuture.supplyAsync(() -> {
            CodeExecutorResponse executeLog = executor.execute(evaluationCommand);
            AssignmentEvaluationResult evaluationResult = TestCaseParser.parseTestCaseSet(executeLog.stdout());
            log.info("[채점 결과]: {}", evaluationResult);

            return evaluationResult;
        }, exec);
    }

    public CompletableFuture<DebugEvaluationResult> validateDebug(DebugValidateCommand request) {
        BaseExecutor<UserDebugCommand> executor = executorFactory.getExecutor(request.language(), UserDebugCommand.class);

        // 각 테스트 케이스별 CompletableFuture 생성
        List<CompletableFuture<DebugEvaluationResult>> futures = null;
        try (ExecutorService exec = Executors.newCachedThreadPool()) {
            futures = request.data().stream()
                .map(data -> CompletableFuture.supplyAsync(() -> {
                    CodeExecutorResponse executeLog = executor.execute(request.withInput(data.input()));
                    log.info("[채점 로그] {}", executeLog);

                    DebugEvaluationResult.TestCaseResult testCaseResult =
                            TestCaseParser.parseTestCase(executeLog.stdout(), data.input(), data.output(), false);
                    log.info("[채점 결과]: {}", testCaseResult);

                    // 각 테스트 케이스를 DebugEvaluationResult 하나로 감싸서 반환
                    return DebugEvaluationResult.perCase(testCaseResult);
                }, exec))
                .toList();
        }



        // 모든 CompletableFuture 완료 후 결과 합치기
        List<CompletableFuture<DebugEvaluationResult>> finalFutures = futures;
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> {
                    List<DebugEvaluationResult> results = finalFutures.stream()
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
                            .map(DebugEvaluationResult::testCases)
                            .reduce(DebugEvaluationResult::merge)
                            .orElse(List.of());

                    return new DebugEvaluationResult(
                            allPassed,
                            totalCount,
                            passedCount,
                            null,
                            totalTime,
                            null,
                            totalMemory,
                            mergedCases
                    );
                });
        }
    }

