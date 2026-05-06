package com.dumva.submissionevaluation.presentation.dto.assignment;

import com.dumva.submissionevaluation.application.dto.assignment.AssignmentSubmissionResult;

import java.time.LocalDateTime;

public record AssignmentSubmissionResponse(

        Long submissionId,
        Long submissionNo,
        String userNickname,
        int totalCorrectCount,
        int totalCaseCount,
        boolean passed,
        String language,
        LocalDateTime submittedAt
) {
    public static AssignmentSubmissionResponse from(AssignmentSubmissionResult result) {
        return new AssignmentSubmissionResponse(
                result.submissionId(),
                result.submissionNo(),
                result.userNickname(),
                result.totalCorrectCount(),
                result.totalCaseCount(),
                result.passed(),
                result.language(),
                result.createdAt()
        );
    }
}
