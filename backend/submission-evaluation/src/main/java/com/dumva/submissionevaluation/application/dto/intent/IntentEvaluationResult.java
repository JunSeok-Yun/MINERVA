package com.dumva.submissionevaluation.application.dto.intent;

import com.dumva.submissionevaluation.application.dto.EvaluationResult;

import java.util.List;

public record IntentEvaluationResult(
        List<IntentItemResult> results,
        boolean passed,
        int totalCount,
        int totalCorrectCount
) implements EvaluationResult {

    public static IntentEvaluationResult of(
            List<IntentItemResult> results,
            boolean passed,
            int totalCount,
            int totalCorrectCount
    ) {
        return new IntentEvaluationResult(
                results,
                passed,
                totalCount,
                totalCorrectCount
        );
    }
}