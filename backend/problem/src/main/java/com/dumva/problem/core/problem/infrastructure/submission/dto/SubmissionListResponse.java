package com.dumva.problem.core.problem.infrastructure.submission.dto;

import java.time.LocalDateTime;
import java.util.List;

public record SubmissionListResponse(
        List<SubmissionInfo> submissions
) {
    public record SubmissionInfo(
            Long id,
            Long problemId,
            Long userId,
            String testType,
            String evaluationResult,
            String submissionDataId,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ){}
}
