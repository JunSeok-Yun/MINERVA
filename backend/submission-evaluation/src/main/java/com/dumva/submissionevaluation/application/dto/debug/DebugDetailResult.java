package com.dumva.submissionevaluation.application.dto.debug;

import com.dumva.submissionevaluation.application.dto.FileEntry;
import com.dumva.submissionevaluation.domain.entity.DebugResult;
import com.dumva.submissionevaluation.domain.entity.mongo.SubmissionData;

import java.time.LocalDateTime;
import java.util.List;

public record DebugDetailResult(
        int totalCorrectCount,
        int totalCaseCount,
        boolean passed,
        int totalExecutionTimeMs,
        int totalMemoryUsedMb,
        String language,
        LocalDateTime createdAt,
        List<FileEntry> files
) {

    public static DebugDetailResult from(DebugResult debugResult, SubmissionData data) {
        int totalCorrect = debugResult.getTestPassedCount() != null
                ? debugResult.getTestPassedCount() : 0;
        int totalCount = debugResult.getTestTotalCount() != null
                ? debugResult.getTestTotalCount() : 0;
        boolean passed = (totalCorrect == totalCount && totalCount > 0);
        int totalExecMs = debugResult.getExecutionTimeMs() != null
                ? debugResult.getExecutionTimeMs() : 0;
        int totalMemoryMb = debugResult.getMemoryUsedMb() != null
                ? debugResult.getMemoryUsedMb() : 0;

        // 파일 매핑
        List<FileEntry> files =
                data.getFiles().stream()
                        .map(file -> new FileEntry(file.getPath(), file.getContent()))
                        .toList();

        return new DebugDetailResult(
                totalCorrect,
                totalCount,
                passed,
                totalExecMs,
                totalMemoryMb,
                data.getLanguage(),
                data.getCreatedAt(),
                files
        );
    }
}
