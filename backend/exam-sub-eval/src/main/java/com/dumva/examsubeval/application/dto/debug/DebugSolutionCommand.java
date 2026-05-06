package com.dumva.examsubeval.application.dto.debug;

import com.dumva.examsubeval.infrastructure.examploblem.response.DebugExamProblem;

import java.util.List;

public record DebugSolutionCommand(
        int timeoutMs,
        int memoryLimitMb,
        List<ExecutionData> data
) {
    public record ExecutionData(
            String input,
            String output,
            boolean isHidden
    ) {}

    public static DebugSolutionCommand from(DebugExamProblem response) {
        return new DebugSolutionCommand(
                response.timeoutMs(),
                response.memoryLimitMb(),
                response.data().stream()
                        .map(d -> new DebugSolutionCommand.ExecutionData(d.input(), d.output(), d.isHidden()))
                        .toList()
        );
    }
}
