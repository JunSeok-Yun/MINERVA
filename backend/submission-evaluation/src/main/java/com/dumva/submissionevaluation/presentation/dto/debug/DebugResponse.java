package com.dumva.submissionevaluation.presentation.dto.debug;

import com.dumva.submissionevaluation.application.dto.debug.DebugEvaluationResult;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

public record DebugResponse(
        boolean passed,
        int totalCount,
        int totalCorrectCount,
        List<TestCaseResult> testCases
) {
    public record TestCaseResult(
            boolean passed,
            long executionTimeMs,
            boolean hidden,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            TestCaseIO io
    ) {}
    // 공개 테스트일 경우 제공
    public record TestCaseIO(
            String input,
            String output,
            String expected
    ) {
        public static TestCaseIO from(DebugEvaluationResult.TestCaseResult.TestCaseIO io) {
            return new TestCaseIO(
                io.input(),
                io.output(),
                io.expected()
            );
        }
    }

    public static DebugResponse from(DebugEvaluationResult result) {
        return new DebugResponse(
                result.passed(),
                result.testTotalCount(),
                result.testPassedCount(),
                result.testCases().stream()
                    .map(DebugResponse::from)
                    .toList()
        );
    }

    private static TestCaseResult from(DebugEvaluationResult.TestCaseResult testcase) {
        return new TestCaseResult(
            testcase.passed(),
            testcase.executionTimeMs(),
            testcase.hidden(),
            testcase.io() == null ? null : TestCaseIO.from(testcase.io())
        );
    }
}
