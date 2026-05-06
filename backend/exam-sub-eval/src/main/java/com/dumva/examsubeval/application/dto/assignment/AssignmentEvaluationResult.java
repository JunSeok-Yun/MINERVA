package com.dumva.examsubeval.application.dto.assignment;

import com.dumva.examsubeval.domain.entity.mongo.GradingResult;
import com.dumva.examsubeval.domain.entity.mongo.GradingTestCase;

import java.util.List;

public record AssignmentEvaluationResult(
        boolean passed,
        int testTotalCount,
        int testPassedCount,
        List<TestCaseResult> testCases
) {

    public record TestCaseResult(
            String testCaseName,
            boolean result,
            boolean isHidden,
            long executionTimeMs
    ) {}

    public GradingResult toEntity() {
        return new GradingResult(
                passed,
                passed,
                testTotalCount,
                testPassedCount,
                testCases.stream().map(testcase ->
                        new GradingTestCase(
                                testcase.result,
                                (int) testcase.executionTimeMs,
                                testcase.isHidden,
                                null
                        )
                ).toList()
        );
    }
}
