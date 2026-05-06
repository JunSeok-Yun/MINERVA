package com.dumva.problem.core.problem.presentation.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ProblemListResponse(
        Long problemId,
        Long problemNo,
        String title,
        String problemType,
        List<String> tags,
        String language,
        long submitCount,
        long solvedCount,
        double solvedRate,
        String submitStatus,
        LocalDateTime lastSubmittedAt
) {
    public static ProblemListResponse of(
            Long problemId,
            Long problemNo,
            String title,
            String problemType,
            List<String> tags,
            String language,
            long submitCount,
            long solvedCount,
            double solvedRate,
            String submitStatus,
            LocalDateTime lastSubmittedAt
    ) {
        return new ProblemListResponse(
                problemId,
                problemNo,
                title,
                problemType,
                tags,
                language,
                submitCount,
                solvedCount,
                solvedRate,
                submitStatus,
                lastSubmittedAt
        );
    }
}
