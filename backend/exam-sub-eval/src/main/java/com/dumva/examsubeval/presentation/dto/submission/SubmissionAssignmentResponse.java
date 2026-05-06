package com.dumva.examsubeval.presentation.dto.submission;

import com.dumva.examsubeval.application.dto.assignment.AssignmentEvaluationResult;

import java.util.List;

public record SubmissionAssignmentResponse(
        boolean passed,
        int testTotalCount,
        int testPassedCount,
        List<TestCaseResult> testCaseResult
){
    public record TestCaseResult(
            String testCaseName,
            boolean result,
            long executionTimeMs
    ) {}

    public static SubmissionAssignmentResponse from(AssignmentEvaluationResult result){
        return new SubmissionAssignmentResponse(result.passed(), result.testTotalCount(), result.testPassedCount(), result.testCases().stream()
                .map(r -> new TestCaseResult(r.testCaseName(), r.result(), r.executionTimeMs()))
                .toList());
    }
}
