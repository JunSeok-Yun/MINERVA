package com.dumva.submissionevaluation.presentation.dto.assignment;

import com.dumva.submissionevaluation.application.dto.assignment.AssignmentDetailResult;

import java.time.LocalDateTime;
import java.util.List;

public record AssignmentDetailResponse(
        LocalDateTime submittedAt,
        int totalCorrectCount,
        int totalCaseCount,
        boolean passed,
        String language,
        List<FileEntry> files

) {
    public record FileEntry(
            String path,
            String content
    ) {
        public static FileEntry from(com.dumva.submissionevaluation.application.dto.FileEntry entry) {
            return new FileEntry(entry.path(), entry.content());
        }
    }

    public static AssignmentDetailResponse from(AssignmentDetailResult result){
        return new AssignmentDetailResponse(
                result.createdAt(),
                result.totalCorrectCount(),
                result.totalCaseCount(),
                result.passed(),
                result.language(),
                result.files().stream().map(FileEntry::from).toList()
        );
    }
}
