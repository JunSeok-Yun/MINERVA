package com.dumva.examsubeval.application.dto.debug;

import com.dumva.examsubeval.domain.entity.mongo.GradingResult;
import com.dumva.examsubeval.domain.entity.mongo.GradingTestCase;
import com.dumva.examsubeval.domain.entity.mongo.GradingTestCaseIO;

import java.util.ArrayList;
import java.util.List;

public record DebugEvaluationResult(
        boolean partialPassed,
        boolean passed,
        int testTotalCount,
        int testPassedCount,
        Integer timeoutMs,
        int totalExecutionTimeMs,
        Integer memoryLimitMb,
        int totalMemoryUsedMb,
        List<TestCaseResult> testCases
) {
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
        ) {
        }
    }

    public GradingResult toEntity() {
        return new GradingResult(
                partialPassed,
                passed,
                testTotalCount,
                testPassedCount,
                testCases.stream().map(testcase ->
                    new GradingTestCase(
                            testcase.passed,
                            testcase.executionTimeMs,
                            testcase.hidden,
                            new GradingTestCaseIO(testcase.io.input(), testcase.io.output(), testcase.io.expected())
                    )
                ).toList()
        );
    }

    public static DebugEvaluationResult perCase(DebugEvaluationResult.TestCaseResult testCaseResult) {
        return new DebugEvaluationResult(
                testCaseResult.passed(),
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

    public static DebugEvaluationResult empty() {
        return new DebugEvaluationResult(
                false, false, 0, 0,
                0, 0, 0, 0,
                List.of()
        );
    }

    public static List<DebugEvaluationResult.TestCaseResult> merge(
            List<DebugEvaluationResult.TestCaseResult> r1,
            List<DebugEvaluationResult.TestCaseResult> r2
    ) {
        List<DebugEvaluationResult.TestCaseResult> combined = new ArrayList<>();
        if (r1 != null) combined.addAll(r1);
        if (r2 != null) combined.addAll(r2);
        return combined;
    }


    public DebugEvaluationResult toUserView() {
        return new DebugEvaluationResult(
                this.partialPassed,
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