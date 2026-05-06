package com.dumva.submissionevaluation.infrastructure.gms.dto;

import java.util.List;

public record CodeReviewLLMRequest(
        List<String> answerComments,
        List<String> userComments
) {

    public static CodeReviewLLMRequest of(List<String> answerComments, List<String> userComments) {
        return new CodeReviewLLMRequest(answerComments, userComments);
    }
}
