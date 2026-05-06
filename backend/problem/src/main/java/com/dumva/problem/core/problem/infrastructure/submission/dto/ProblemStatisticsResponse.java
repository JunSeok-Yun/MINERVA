package com.dumva.problem.core.problem.infrastructure.submission.dto;


public record ProblemStatisticsResponse(
        Long problemId,
        long totalSubmissions,
        long passedSubmissions,
        double passRate
) {
    public static ProblemStatisticsResponse empty(Long problemId) {

        return new ProblemStatisticsResponse(problemId, 0L, 0L, 0.0);
    }
}
