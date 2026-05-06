package com.dumva.submissionevaluation.infrastructure.problem.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Problem 서비스로부터 받아오는 의도 파악 가이드 응답
 */
public record IntentSolutionResponse(
        @JsonProperty("intent_solutions")
        List<IntentSolution> intentSolutions
) {
    public record IntentSolution(
            @JsonProperty("question_number")
            int questionNumber,
            String answer
    ) {}
}
