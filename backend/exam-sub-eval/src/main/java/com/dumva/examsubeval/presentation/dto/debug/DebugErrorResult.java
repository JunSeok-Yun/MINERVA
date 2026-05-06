package com.dumva.examsubeval.presentation.dto.debug;

public record DebugErrorResult(
        int exitCode,
        long totalExecutionTimeMs,
        String stderr
) {}