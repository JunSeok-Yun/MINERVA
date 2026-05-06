package com.dumva.exam.core.exam.infrastructure.grading.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ExamIntentCommentSolution(

        @JsonProperty("questionNumber")
        Integer questionNumber,

        @JsonProperty("startLine")
        Integer startLine,

        @JsonProperty("endLine")
        Integer endLine,

        @JsonProperty("comment")
        String comment
) {
}
