package com.dumva.submissionevaluation.application.dto.codereview;

import java.util.List;

public record CodeReviewSolutionCommand(
        int passThreshold,
        List<CodeReviewSolution> codeReviewSolutions
) {
    public static CodeReviewSolutionCommand of(int passThreshold, List<CodeReviewSolution> codeReviewSolutions) {
        return new CodeReviewSolutionCommand(passThreshold, codeReviewSolutions);
    }

    public record CodeReviewSolution(
            int questionNumber,
            int startLine,
            int endLine,
            String comment,
            boolean isCore
    ) {
        public static CodeReviewSolution of(int questionNumber, int startLine, int endLine, String comment, boolean isCore) {
            return new CodeReviewSolution(questionNumber, startLine, endLine, comment, isCore);
        }
    }
}
