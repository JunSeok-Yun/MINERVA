package com.dumva.submissionevaluation.infrastructure.problem.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record DebugSolutionResponse(
        Long problemId,
        String language,
        int timeoutMs,
        int memoryLimitMb,
        List<ExecutionData> data
) {
    public record ExecutionData(
            String input,
            String output,
            @JsonProperty("isHidden") boolean isHidden
    ) {}
}
