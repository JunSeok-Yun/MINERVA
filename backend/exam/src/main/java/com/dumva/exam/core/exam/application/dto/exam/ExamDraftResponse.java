package com.dumva.exam.core.exam.application.dto.exam;

import java.time.LocalDateTime;

public record ExamDraftResponse(
        Long draftId,
        ExamDraftData draftData,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ExamDraftResponse of(
            Long draftId,
            ExamDraftData draftData,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        return new ExamDraftResponse(draftId, draftData, createdAt, updatedAt);
    }

    public static ExamDraftResponse empty() {
        return new ExamDraftResponse(null, null, null, null);
    }
}
