package com.dumva.problem.core.problem.application.dto.intent;

public record IntentQuestionAnswerRequest(
        Integer questionNumber,
        String question,
        String answer,
        Integer startLine,
        Integer endLine
) {
}
