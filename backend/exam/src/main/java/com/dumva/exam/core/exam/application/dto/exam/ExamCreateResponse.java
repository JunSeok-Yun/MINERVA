package com.dumva.exam.core.exam.application.dto.exam;

public record ExamCreateResponse(
        Long examId,
        Boolean isDraft
) {
    public static ExamCreateResponse of (Long examId, Boolean isDraft) {
        return new ExamCreateResponse(examId, isDraft);
    }
}
