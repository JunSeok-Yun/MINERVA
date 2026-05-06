package com.dumva.submissionevaluation.application.dto;

public record KeysetCursor(
        Long submissionId
) {
    public static KeysetCursor of(Long submissionId) {
        return new KeysetCursor(submissionId);
    }
}
