package com.dumva.examsubeval.infrastructure.executor.response;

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