package com.dumva.submissionevaluation.application.dto.intent;

public record IntentItemResult(
        int questionNumber,
        boolean isCorrect,
        String llmComment
) {
    public static IntentItemResult of(int questionNumber, boolean isCorrect, String llmComment) {
        return new IntentItemResult(questionNumber, isCorrect, llmComment);
    }
}