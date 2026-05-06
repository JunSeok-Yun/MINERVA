package com.dumva.problem.core.problem.application.dto.debugging;

public record TestCaseResponse(
        Integer testCaseNumber,
        String inputData,
        String outputData
) {
    public static TestCaseResponse of(
            Integer testCaseNumber,
            String inputData,
            String outputData
    ) {
        return new TestCaseResponse(testCaseNumber,
                inputData, outputData);
    }
}
