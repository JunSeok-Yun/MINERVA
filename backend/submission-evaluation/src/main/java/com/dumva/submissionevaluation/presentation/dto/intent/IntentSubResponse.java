package com.dumva.submissionevaluation.presentation.dto.intent;

import com.dumva.submissionevaluation.application.dto.intent.IntentSubResult;

import java.time.LocalDateTime;

public record IntentSubResponse(
        Long submissionId,
        Long submissionNo,
        String userNickname,
        int totalCorrectCount,
        boolean passed,
        LocalDateTime submittedAt
) {
    public static IntentSubResponse from(IntentSubResult result) {
        return new IntentSubResponse(
                result.submissionId(),
                result.submissionNo(),
                result.userNickname(),
                result.totalCorrectCount(),
                result.passed(),
                result.createdAt()
        );
    }
}
