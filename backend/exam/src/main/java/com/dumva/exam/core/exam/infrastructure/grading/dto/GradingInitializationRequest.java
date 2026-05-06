package com.dumva.exam.core.exam.infrastructure.grading.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.List;

public record GradingInitializationRequest(
        @JsonProperty("examTitle")
        String examTitle,

        @JsonProperty("examId")
        Long examId,

        @JsonProperty("authorId")
        Long authorId,

        @JsonProperty("examStartTime")
        LocalDateTime examStartTime,

        @JsonProperty("examEndTime")
        LocalDateTime examEndTime,

        @JsonProperty("problems")
        List<ExamProblemRequest> problems
) {
}
