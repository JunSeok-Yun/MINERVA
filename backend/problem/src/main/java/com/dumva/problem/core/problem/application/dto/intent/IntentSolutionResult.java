package com.dumva.problem.core.problem.application.dto.intent;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record IntentSolutionResult(
        @JsonProperty("intent_solutions")
        List<IntentSolution> intentSolutions
) {
    public static IntentSolutionResult of(List<IntentSolution> solutions) {
        return new IntentSolutionResult(solutions);
    }
}
