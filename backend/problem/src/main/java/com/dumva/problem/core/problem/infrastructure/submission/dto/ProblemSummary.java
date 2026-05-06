package com.dumva.problem.core.problem.infrastructure.submission.dto;

import java.time.LocalDateTime;

public record ProblemSummary(
        Long problemId,
        long totalSubmissions,
        long passedSubmissions,
        double passRate,
        String latestResult,
        LocalDateTime latestSubmittedAt
) {
    public static ProblemSummary empty(Long problemId) {
        return new ProblemSummary(problemId, 0L, 0L, 0.0, null, null);
    }
}
