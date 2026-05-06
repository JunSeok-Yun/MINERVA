package com.dumva.submissionevaluation.application.dto.intent;

import com.dumva.submissionevaluation.domain.entity.mongo.IntentComment;

import java.time.LocalDateTime;
import java.util.List;

public record IntentDetailResult(
        List<IntentComment> intentComments,
        LocalDateTime createdAt
) {
    public static IntentDetailResult of(List<IntentComment> intentComments, LocalDateTime createdAt) {
        return new IntentDetailResult(intentComments, createdAt);
    }
}
