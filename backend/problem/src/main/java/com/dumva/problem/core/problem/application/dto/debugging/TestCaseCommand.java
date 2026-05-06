package com.dumva.problem.core.problem.application.dto.debugging;

public record TestCaseCommand(
        Integer testCaseNumber,
        Boolean isHidden,
        String inputData,
        String outputData
) {
    public TestCaseCommand {
        if (isHidden == null) {
            isHidden = false;
        }
    }
}
