package com.dumva.exam.core.problem.application.dto.intent;

public record IntentQuestionAnswerCommand(
        Integer questionNumber,
        String question,
        String answer,
        Integer startLine,
        Integer endLine
) {
}
