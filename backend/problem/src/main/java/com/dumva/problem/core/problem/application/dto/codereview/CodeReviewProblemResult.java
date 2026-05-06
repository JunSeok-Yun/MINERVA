package com.dumva.problem.core.problem.application.dto.codereview;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.List;

public record CodeReviewProblemResult(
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
        @JsonProperty("weaknessHint")
        AnswerCount answerCount
) {
    public static CodeReviewProblemResult of (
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
            AnswerCount answerCount
    ){
        return new CodeReviewProblemResult(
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
                answerCount
        );
    }

    public record AnswerCount(
            Integer core,
            Integer minor,
            Integer total,
            Integer required
    ){
        public static AnswerCount of(Integer core, Integer minor, Integer total, Integer required){
            return new AnswerCount(core, minor, total, required);
        }
    }
}
