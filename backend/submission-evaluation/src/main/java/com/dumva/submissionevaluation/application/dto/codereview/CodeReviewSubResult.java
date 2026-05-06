package com.dumva.submissionevaluation.application.dto.codereview;

import java.time.LocalDateTime;

public record CodeReviewSubResult(
        Long submissionId,
        Long submissionNo,
        String userNickname,
        int coreCorrectCount,
        int totalCorrectCount,
        boolean passed,
        LocalDateTime createdAt
) {
}
