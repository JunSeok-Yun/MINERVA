package com.dumva.submissionevaluation.presentation.dto.codereview;

import com.dumva.submissionevaluation.application.dto.codereview.CodeReviewEvaluationResult;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "코드 리뷰 평가 결과")
public record CodeReviewResponse(
        @Schema(description = "통과 여부", example = "true")
        boolean passed,
        @Schema(description = "코어 문제 총 개수", example = "5")
        int coreCount,
        @Schema(description = "코어 문제 정답 개수", example = "4")
        int coreCorrectCount,
        @Schema(description = "전체 문제 총 개수", example = "10")
        int totalCount,
        @Schema(description = "전체 문제 정답 개수", example = "8")
        int totalCorrectCount
) {
    public static CodeReviewResponse from(CodeReviewEvaluationResult result) {
        return new CodeReviewResponse(
                result.passed(),
                result.coreCount(),
                result.coreCorrectCount(),
                result.totalCount(),
                result.totalCorrectCount()
        );
    }
}