package com.dumva.submissionevaluation.application.dto.debug;

import com.dumva.submissionevaluation.application.dto.EvaluationResult;

import java.util.ArrayList;
import java.util.List;

public record DebugEvaluationResult (
        boolean passed,
        int testTotalCount,
        int testPassedCount,
        Integer timeoutMs,
        int totalExecutionTimeMs,
        Integer memoryLimitMb,
        int totalMemoryUsedMb,
        List<TestCaseResult> testCases
) implements EvaluationResult {

    public record TestCaseResult(
            boolean passed,
            int executionTimeMs,
            int memoryUsedMb,
            boolean hidden,
            TestCaseIO io
    ) {
        public record TestCaseIO(
                String input,
                String output,
                String expected
        ) {}
    }

    // merge
    public static List<DebugEvaluationResult.TestCaseResult> merge(
            List<DebugEvaluationResult.TestCaseResult> r1,
            List<DebugEvaluationResult.TestCaseResult> r2
    ) {
        List<DebugEvaluationResult.TestCaseResult> combined = new ArrayList<>();
        if (r1 != null) combined.addAll(r1);
        if (r2 != null) combined.addAll(r2);
        return combined;
    }

    // 빈 결과 반환용
    public static DebugEvaluationResult empty() {
        return new DebugEvaluationResult(
                false, 0, 0,
                0, 0, 0, 0,
                List.of()
        );
    }

    public static DebugEvaluationResult perCase(DebugEvaluationResult.TestCaseResult testCaseResult) {
        return new DebugEvaluationResult(
                testCaseResult.passed(),
                1, // testTotalCount
                testCaseResult.passed() ? 1 : 0, // testPassedCount
                null,
                testCaseResult.executionTimeMs(),
                null,
                testCaseResult.memoryUsedMb(),
                List.of(testCaseResult)
        );
    }

    public DebugEvaluationResult toUserView() {
        return new DebugEvaluationResult(
                this.passed,
                this.testTotalCount,
                this.testPassedCount,
                this.timeoutMs(),
                this.totalExecutionTimeMs(),
                this.memoryLimitMb(),
                this.totalMemoryUsedMb(),
                this.testCases().stream()
                        .filter(tc -> !tc.hidden())
                        .toList()
        );
    }
}
