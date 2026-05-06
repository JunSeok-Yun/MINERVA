package com.dumva.problem.core.problem.infrastructure.submission.dto;

public record StatisticsResponse(
        Long problemId,
        long totalSubmissions,
        long passedSubmissions,
        double passRate,
        Boolean passed
) {
    public static StatisticsResponse empty(Long problemId) {
        return new StatisticsResponse(problemId, 0L, 0L, 0.0, null);
    }
}
