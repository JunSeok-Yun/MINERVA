package com.dumva.problem.core.problem.application.dto.codereview;

import com.dumva.problem.core.problem.domain.entity.codereview.CodeReviewAnswer;
import com.fasterxml.jackson.annotation.JsonProperty;

public record CodeReviewSolution(
        @JsonProperty("question_number")
        Integer questionNumber,

        @JsonProperty("start_line")
        Integer startLine,

        @JsonProperty("end_line")
        Integer endLine,

        String comment,

        @JsonProperty("is_core")
        Boolean isCore
) {
    public static CodeReviewSolution from(CodeReviewAnswer answer) {
        return new CodeReviewSolution(
                answer.getAnswerNumber(),
                answer.getStartLine(),
                answer.getEndLine(),
                answer.getAnswer(),
                answer.getIsCore()
        );
    }
}
