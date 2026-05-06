package com.dumva.submissionevaluation.application.dto.codereview;

import com.dumva.submissionevaluation.application.dto.EvaluationResult;

import java.util.List;

// 최종 채점 결과
public record CodeReviewEvaluationResult(
        List<CodeReviewItemResult> results,
        boolean passed,
        int coreCount,
        int coreCorrectCount,
        int totalCount,
        int totalCorrectCount,
        int passThreshold
) implements EvaluationResult {

    public static CodeReviewEvaluationResult of(
            List<CodeReviewItemResult> results,
            boolean passed,
            int coreCount,
            int coreCorrectCount,
            int totalCount,
            int totalCorrectCount,
            int passThreshold
    ) {
        return new CodeReviewEvaluationResult(
                results,
                passed,
                coreCount,
                coreCorrectCount,
                totalCount,
                totalCorrectCount,
                passThreshold
        );
    }
}
