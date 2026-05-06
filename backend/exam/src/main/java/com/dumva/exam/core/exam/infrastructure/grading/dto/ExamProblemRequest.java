package com.dumva.exam.core.exam.infrastructure.grading.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record ExamProblemRequest(

        @JsonProperty("problemId")
        Long problemId,

        @JsonProperty("title")
        String title,

        @JsonProperty("problemType")
        String problemType,

        @JsonProperty("totalQuestionCount")
        Integer totalQuestionCount,

        @JsonProperty("problemCode")
        String problemCode,

        @JsonProperty("language")
        String language,

        @JsonProperty("solutionReviews")
        List<ExamReviewSolution> solutionReviews,

        @JsonProperty("solutionIntentComments")
        List<ExamIntentCommentSolution> solutionIntentComments,

        @JsonProperty("solutionEntrypoint")
        String solutionEntryPoint,

        @JsonProperty("solutionFiles")
        List<ExamFileStructure> solutionFiles
) {
}
