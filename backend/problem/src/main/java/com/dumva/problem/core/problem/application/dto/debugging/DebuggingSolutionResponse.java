package com.dumva.problem.core.problem.application.dto.debugging;

import java.util.List;

public record DebuggingSolutionResponse(
        Long problemId,
        String language,
        int timeoutMs,
        int memoryLimitMb,
        List<ExecutionData> data
) {
    public static DebuggingSolutionResponse of (
            Long problemId,
            String language,
            int timeoutMs,
            int memoryLimitMb,
            List<ExecutionData> data
    ) {
        return new DebuggingSolutionResponse(problemId, language, timeoutMs, memoryLimitMb, data);
    }
}
