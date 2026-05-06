package com.dumva.submissionevaluation.infrastructure.gms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record CodeReviewLLMResponse(
        List<LLMEvaluationResult> evaluations
) {
    public record LLMEvaluationResult(
            @JsonProperty("userCommentIndex") Integer userCommentIndex,
            @JsonProperty("matchedAnswerIndex") Integer matchedAnswerIndex,
            @JsonProperty("isCorrect") boolean isCorrect,
            @JsonProperty("llmComment") String llmComment
    ) {
    }
}