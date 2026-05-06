package com.dumva.problem.core.problem.application.dto.intent;

import java.time.LocalDateTime;
import java.util.List;

public record IntentProblemResult(
        Long problemId,
        Long problemNo,
        String title,
        String problemType,
        String language,
        String authorName,
        List<String> tags,
        LocalDateTime createdAt,
        String description,
        String content,
        String submitStatus,
        Long submitCount,
        Long solvedCount,
        Double solvedRate,
        LocalDateTime lastSubmittedAt,
        List<Highlight> highlights
) {
    public static IntentProblemResult of(
            Long problemId,
            Long problemNo,
            String title,
            String problemType,
            String language,
            String authorName,
            List<String> tags,
            LocalDateTime createdAt,
            String description,
            String content,
            String submitStatus,
            Long submitCount,
            Long solvedCount,
            Double solvedRate,
            LocalDateTime lastSubmittedAt,
            List<Highlight> highlights
    ){
        return new IntentProblemResult(
                problemId,
                problemNo,
                title,
                problemType,
                language,
                authorName,
                tags,
                createdAt,
                description,
                content,
                submitStatus,
                submitCount,
                solvedCount,
                solvedRate,
                lastSubmittedAt,
                highlights
        );
    }

    public record Highlight(
            Integer questionNumber,
            Integer startLine,
            Integer endLine,
            String question
    ) {
        public static Highlight of(Integer questionNumber, Integer startLine, Integer endLine, String question) {
            return new Highlight(questionNumber, startLine, endLine, question);
        }
    }
}
