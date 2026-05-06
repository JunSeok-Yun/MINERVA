package com.dumva.submissionevaluation.presentation.dto.debug;

import com.dumva.submissionevaluation.application.dto.debug.DebugDetailResult;

import java.time.LocalDateTime;
import java.util.List;

public record DebugDetailResponse(
        int totalCorrectCount,
        int totalCaseCount,
        boolean passed,
        int totalExecutionTimeMs,
        int totalMemoryUsedMb,
        String language,
        LocalDateTime submittedAt,
        List<FileEntry> files
) {
    public record FileEntry(
            String path,
            String content
    ) {
        public static DebugDetailResponse.FileEntry from(com.dumva.submissionevaluation.application.dto.FileEntry entry) {
            return new DebugDetailResponse.FileEntry(entry.path(), entry.content());
        }
    }

    public static DebugDetailResponse from(DebugDetailResult result) {
        return new DebugDetailResponse(
                result.totalCorrectCount(),
                result.totalCaseCount(),
                result.passed(),
                result.totalExecutionTimeMs(),
                result.totalMemoryUsedMb(),
                result.language(),
                result.createdAt(),
                result.files().stream().map(FileEntry::from).toList()
        );
    }
}
