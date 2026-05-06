package com.dumva.submissionevaluation.application.dto.intent;

import java.util.List;

public record IntentSolutionCommand(
        List<IntentSolution> intentSolutions
) {
    public static IntentSolutionCommand of(List<IntentSolution> intentSolutions) {
        return new IntentSolutionCommand(intentSolutions);
    }

    public record IntentSolution(
            int questionNumber,
            String answer
    ) {
        public static IntentSolution of(int questionNumber, String answer) {
            return new IntentSolution(questionNumber, answer);
        }
    }
}