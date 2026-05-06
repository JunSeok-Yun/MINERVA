package com.dumva.problem.core.problem.application.dto.codereview;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record CodeReviewSolutionResult(
        @JsonProperty("pass_threshold")
        Integer passThreshold,

        @JsonProperty("code_review_solutions")
        List<CodeReviewSolution> codeReviewSolutions
) {
    public static CodeReviewSolutionResult of(Integer passThreshold, List<CodeReviewSolution> solutions) {
        return new CodeReviewSolutionResult(passThreshold, solutions);
    }
}
