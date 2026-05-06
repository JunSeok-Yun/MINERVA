package com.dumva.submissionevaluation.presentation.dto.assignment;

import com.dumva.submissionevaluation.application.dto.assignment.AssignmentEvaluationResult;
import lombok.Builder;

import java.util.List;

@Builder
public record AssignmentResponse (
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

    public static AssignmentResponse from(AssignmentEvaluationResult result){
        return new AssignmentResponse(result.passed(), result.testTotalCount(), result.testPassedCount(), result.testCaseResult().stream()
                .map(r -> new TestCaseResult(r.testCaseName(), r.result(), r.executionTimeMs()))
                .toList());
    }
}
