package com.dumva.submissionevaluation.domain.repository.dto;

public record ProblemStatisticsDto(
        Long problemId,
        int totalCount,
        int correctCount
) {
    public static ProblemStatisticsDto of(Long problemId, int totalCount, int correctCount) {
        return new ProblemStatisticsDto(problemId, totalCount, correctCount);
    }

    public static ProblemStatisticsDto none(Long problemId) {
        return new  ProblemStatisticsDto(problemId, 0, 0);
    }
}