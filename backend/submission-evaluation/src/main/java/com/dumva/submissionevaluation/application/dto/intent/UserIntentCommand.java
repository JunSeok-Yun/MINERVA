package com.dumva.submissionevaluation.application.dto.intent;

import com.dumva.submissionevaluation.domain.entity.mongo.IntentComment;

public record UserIntentCommand(
        int questionNumber,
        String comment
) {
    public static UserIntentCommand of(int questionNumber, String answer) {
        return new UserIntentCommand(questionNumber, answer);
    }

    public IntentComment toComment() {
        return IntentComment.of(
                this.questionNumber,
                this.comment
        );
    }
}