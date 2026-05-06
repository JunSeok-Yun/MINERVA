package com.dumva.problem.core.problem.application.dto.assignment;

import com.dumva.problem.core.problem.application.dto.FileStructureResponse;

import java.time.LocalDateTime;
import java.util.List;

public record AssignmentProblemDetailResult(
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
        String submitStatus,
        Long submitCount,
        Long solvedCount,
        Double solvedRate,
        LocalDateTime lastSubmittedAt

) {
    public static AssignmentProblemDetailResult of(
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
            String submitStatus,
            Long submitCount,
            Long solvedCount,
            Double solvedRate,
            LocalDateTime lastSubmittedAt
    ) {
        return new AssignmentProblemDetailResult(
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
                submitStatus,
                submitCount,
                solvedCount,
                solvedRate,
                lastSubmittedAt
        );
    }
}
