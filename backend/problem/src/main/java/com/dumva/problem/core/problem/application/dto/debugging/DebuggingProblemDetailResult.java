package com.dumva.problem.core.problem.application.dto.debugging;

import com.dumva.problem.core.problem.application.dto.FileStructureResponse;

import java.time.LocalDateTime;
import java.util.List;

public record DebuggingProblemDetailResult(
        Long problemId,
        Long problemNo,
        String title,
        String problemType,
        String language,
        String authorName,
        List<String> tags,
        LocalDateTime createdAt,
        String description,
        List<FileStructureResponse> fileStructures,
        Integer timeoutMs,
        Integer memoryLimitMb,
        List<TestCaseResponse> testCases,
        String submitStatus,
        Long submitCount,
        Long solvedCount,
        Double solvedRate,
        LocalDateTime lastSubmittedAt
) {
    public static DebuggingProblemDetailResult of(
            Long problemId,
            Long problemNo,
            String title,
            String problemType,
            String language,
            String authorName,
            List<String> tags,
            LocalDateTime createdAt,
            String description,
            List<FileStructureResponse> fileStructures,
            Integer timeoutMs,
            Integer memoryLimitMb,
            List<TestCaseResponse> testCases,
            String submitStatus,
            Long submitCount,
            Long solvedCount,
            Double solvedRate,
            LocalDateTime lastSubmittedAt
    ) {
        return new DebuggingProblemDetailResult(
                problemId,
                problemNo,
                title,
                problemType,
                language,
                authorName,
                tags,
                createdAt,
                description,
                fileStructures,
                timeoutMs,
                memoryLimitMb,
                testCases,
                submitStatus,
                submitCount,
                solvedCount,
                solvedRate,
                lastSubmittedAt
        );
    }
}
