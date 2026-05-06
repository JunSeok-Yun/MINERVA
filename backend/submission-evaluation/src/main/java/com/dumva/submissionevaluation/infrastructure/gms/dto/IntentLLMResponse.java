package com.dumva.submissionevaluation.infrastructure.gms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record IntentLLMResponse(
        List<IntentEvaluationItem> evaluations
) {
    public record IntentEvaluationItem(
            @JsonProperty("questionNumber") Integer questionNumber,
            @JsonProperty("isCorrect") boolean isCorrect,
            @JsonProperty("llmComment") String llmComment
    ) {
    }
}