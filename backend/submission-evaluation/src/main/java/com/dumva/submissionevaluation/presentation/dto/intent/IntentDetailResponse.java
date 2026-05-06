package com.dumva.submissionevaluation.presentation.dto.intent;

import com.dumva.submissionevaluation.application.dto.intent.IntentDetailResult;

import java.time.LocalDateTime;
import java.util.List;

public record IntentDetailResponse(
        List<IntentComment> intentComments,
        LocalDateTime submittedAt
) {
    public static IntentDetailResponse of(List<IntentComment> intentComments, LocalDateTime submittedAt) {
        return new IntentDetailResponse(intentComments, submittedAt);
    }

    public static IntentDetailResponse from(IntentDetailResult result) {
        List<IntentComment> comments = result.intentComments().stream()
                .map(intentComment -> IntentComment.of(
                        intentComment.getQuestionNumber(),
                        intentComment.getComment()
                ))
                .toList();
        return IntentDetailResponse.of(comments, result.createdAt());
    }

    public record IntentComment(
            int questionNumber,
            String comment
    ) {
        public static IntentComment of(int questionNumber, String comment) {
            return new IntentComment(questionNumber, comment);
        }
    }
}
