package com.dumva.submissionevaluation.infrastructure.gms.dto;

import java.util.List;

public record IntentLLMRequest(
        List<QuestionAnswer> questions
) {
    public static IntentLLMRequest of(List<QuestionAnswer> questions) {
        return new IntentLLMRequest(questions);
    }

    public record QuestionAnswer(
            int questionNumber,
            String correctAnswer,
            String userAnswer
    ) {
        public static QuestionAnswer of(int questionNumber, String correctAnswer, String userAnswer) {
            return new QuestionAnswer(questionNumber, correctAnswer, userAnswer);
        }
    }
}