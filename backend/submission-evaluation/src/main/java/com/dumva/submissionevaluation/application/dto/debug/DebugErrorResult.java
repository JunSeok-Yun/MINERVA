package com.dumva.submissionevaluation.application.dto.debug;

public record DebugErrorResult(
        int exitCode,
        long totalExecutionTimeMs,
        String stderr
) {}