package com.dumva.submissionevaluation.application.dto.assignment;

import com.dumva.submissionevaluation.application.dto.EvaluationResult;

import java.util.List;

public record AssignmentEvaluationResult(
        boolean passed,
        int testTotalCount,
        int testPassedCount,
        List<TestCaseResult> testCaseResult
) implements EvaluationResult {

    public record TestCaseResult(
            String testCaseName,
            boolean result,
            long executionTimeMs
    ) {}
    public static AssignmentEvaluationResult of(boolean passed, int testTotalCount, int testPassedCount, List<TestCaseResult> testCaseResult) {
        return new AssignmentEvaluationResult(passed, testTotalCount, testPassedCount, testCaseResult);
    }
}
