package com.dumva.submissionevaluation.infrastructure.problem.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Problem 서비스로부터 받아오는 코드 리뷰 가이드 응답
 */
public record CodeReviewSolutionResponse(
        @JsonProperty("pass_threshold")
        int passThreshold,
        @JsonProperty("code_review_solutions")
        List<CodeReviewSolution> codeReviewSolutions
) {
    public record CodeReviewSolution(
            @JsonProperty("question_number")
            int questionNumber,
            @JsonProperty("start_line")
            int startLine,
            @JsonProperty("end_line")
            int endLine,
            String comment,
            @JsonProperty("is_core")
            boolean isCore
    ) {}
}