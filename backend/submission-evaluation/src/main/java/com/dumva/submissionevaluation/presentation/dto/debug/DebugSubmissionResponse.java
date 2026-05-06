package com.dumva.submissionevaluation.presentation.dto.debug;

import com.dumva.submissionevaluation.application.dto.debug.DebugSubmissionResult;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

public record DebugSubmissionResponse(
        Long submissionId,
        Long submissionNo,
        String userNickname,
        boolean passed,
        int testTotalCount,
        int testPassedCount,
        LocalDateTime submittedAt,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        Integer totalExecutionTimeMs,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        Integer totalMemoryUsedMb
) {
    public static DebugSubmissionResponse from(DebugSubmissionResult result) {
        return new DebugSubmissionResponse(
                result.submissionId(),
                result.submissionNo(),
                result.userNickname(),
                result.passed(),
                result.testTotalCount(),
                result.testPassedCount(),
                result.createAt(),
                result.totalExecutionTimeMs(),
                result.totalMemoryUsedMb()
        );
    }
}
