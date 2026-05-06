package com.dumva.submissionevaluation.presentation.dto.codereview;

import com.dumva.submissionevaluation.application.dto.codereview.CodeReviewSubResult;

import java.time.LocalDateTime;

public record CodeReviewSubResponse(
        Long submissionId,
        Long submissionNo,
        String userNickname,
        int coreCorrectCount,
        int totalCorrectCount,
        boolean passed,
        LocalDateTime submittedAt
) {
    public static CodeReviewSubResponse from(CodeReviewSubResult result) {
        return new CodeReviewSubResponse(
                result.submissionId(),
                result.submissionNo(),
                result.userNickname(),
                result.coreCorrectCount(),
                result.totalCorrectCount(),
                result.passed(),
                result.createdAt()
        );
    }
}
