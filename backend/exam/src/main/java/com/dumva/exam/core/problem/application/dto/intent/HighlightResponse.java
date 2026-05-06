package com.dumva.exam.core.problem.application.dto.intent;

public record HighlightResponse(
        Integer questionNumber,
        Integer startLine,
        Integer endLine,
        String question
) {
    public static HighlightResponse of(
            Integer questionNumber,
            Integer startLine,
            Integer endLine,
            String question
    ) {
        return new HighlightResponse(questionNumber, startLine, endLine, question);
    }
}
