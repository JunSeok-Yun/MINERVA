package com.dumva.submissionevaluation.application.dto.assignment;

import com.dumva.submissionevaluation.application.dto.FileEntry;
import com.dumva.submissionevaluation.domain.entity.AssignmentResult;
import com.dumva.submissionevaluation.domain.entity.Submission;
import com.dumva.submissionevaluation.domain.entity.mongo.SubmissionData;

import java.time.LocalDateTime;
import java.util.List;

public record AssignmentDetailResult(
        Long submissionId,
        LocalDateTime createdAt,
        int totalCorrectCount,
        int totalCaseCount,
        boolean passed,
        String language,
        List<FileEntry> files
) {
    public static AssignmentDetailResult from(AssignmentResult assignment, SubmissionData submissionData){
        return new AssignmentDetailResult(
                assignment.getId(),
                assignment.getCreatedAt(),
                assignment.getTestPassedCount(),
                assignment.getTestTotalCount(),
                assignment.getSubmission().getEvaluationResult() == Submission.EvaluationResult.PASS,
                submissionData.getLanguage(),
                submissionData.getFiles().stream()
                        .map(file -> FileEntry.of(file.getPath(), file.getContent()))
                        .toList()

        );
    }
}
