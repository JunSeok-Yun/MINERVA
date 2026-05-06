package com.dumva.submissionevaluation.application.dto.assignment;

import com.dumva.submissionevaluation.domain.entity.AssignmentResult;
import com.dumva.submissionevaluation.domain.entity.mongo.SubmissionData;

import java.time.LocalDateTime;

public record AssignmentSubmissionResult(
        Long submissionId,
        Long submissionNo,
        String userNickname,
        int totalCorrectCount,
        int totalCaseCount,
        boolean passed,
        String language,
        LocalDateTime createdAt
) {

    public static AssignmentSubmissionResult from(AssignmentResult assignment, SubmissionData submissionData) {
        return new AssignmentSubmissionResult(
                assignment.getId(),
                assignment.getSubmission().getId(),
                assignment.getSubmission().getUserNickname(),
                assignment.getTestPassedCount(),
                assignment.getTestTotalCount(),
                assignment.getTestTotalCount() == assignment.getTestPassedCount(),
                submissionData.getLanguage(),
                assignment.getCreatedAt()
        );
    }
}
