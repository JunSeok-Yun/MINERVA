package com.dumva.submissionevaluation.infrastructure.executor.dto;

import lombok.Builder;

@Builder
public record CodeExecutorResponse(
        String stdout,
        String stderr,
        int exitCode,
        long executionTimeMs
) {
    public boolean passed() {
        return exitCode == 0;
    }
}
