package com.dumva.submissionevaluation.presentation.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "문제별 제출 통계")
public record StatisticsResponse(
        @Schema(description = "문제 ID", example = "1")
        Long problemId,

        @Schema(description = "전체 제출 수", example = "100")
        long totalSubmissions,

        @Schema(description = "통과(PASS) 수", example = "75")
        long passedSubmissions,

        @Schema(description = "통과율(%)", example = "75.0")
        double passRate,

        @Schema(
                description = "사용자의 문제 풀이 상태" +
                        "true: 문제를 통과함, false: 시도했지만 실패함, null: 아직 시도하지 않음",
                example = "true"
        )
        Boolean passed
) {
    public static StatisticsResponse of(Long problemId, long totalSubmissions, long passedSubmissions, Boolean passed) {
        double passRate = totalSubmissions > 0
                ? (double) passedSubmissions / totalSubmissions * 100
                : 0.0;

        return new StatisticsResponse(problemId, totalSubmissions, passedSubmissions, passRate, passed);
    }

    public static StatisticsResponse none(Long problemId) {
        return new StatisticsResponse(problemId, 0L, 0L, 0, null);
    }
}