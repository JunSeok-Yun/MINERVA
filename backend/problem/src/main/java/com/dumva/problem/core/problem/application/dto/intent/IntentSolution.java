package com.dumva.problem.core.problem.application.dto.intent;

import com.dumva.problem.core.problem.domain.entity.intent.IntentQuestionAnswer;
import com.fasterxml.jackson.annotation.JsonProperty;

public record IntentSolution(
        @JsonProperty("question_number")
        Integer questionNumber,

        String answer
) {
    public static IntentSolution from(IntentQuestionAnswer answer) {
        return new IntentSolution(
                answer.getQuestionNumber(),
                answer.getAnswer()
        );
    }
}
