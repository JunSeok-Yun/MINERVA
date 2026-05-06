package com.dumva.submissionevaluation.presentation.dto.intent;

import com.dumva.submissionevaluation.application.dto.intent.IntentEvaluationResult;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "의도 평가 결과")
public record IntentResponse(
        @Schema(description = "통과 여부", example = "true")
        boolean passed,
        @Schema(description = "전체 문제 총 개수", example = "10")
        int totalCount,
        @Schema(description = "전체 문제 정답 개수", example = "8")
        int totalCorrectCount
) {
    public static IntentResponse from(IntentEvaluationResult intentEvaluationResult) {
        return new IntentResponse(
                intentEvaluationResult.passed(),
                intentEvaluationResult.totalCount(),
                intentEvaluationResult.totalCorrectCount()
        );
    }
}
