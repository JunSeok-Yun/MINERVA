package com.dumva.exam.core.problem.application.dto.codereview;

public record CodeReviewAnswerCommand(
        Integer answerNumber,
        String answer,
        Integer startLine,
        Integer endLine
) {
}
