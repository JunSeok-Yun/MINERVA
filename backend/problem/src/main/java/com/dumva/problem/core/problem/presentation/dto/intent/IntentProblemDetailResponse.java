package com.dumva.problem.core.problem.presentation.dto.intent;

import com.dumva.problem.core.problem.application.dto.intent.IntentProblemResult;

import java.time.LocalDateTime;
import java.util.List;

public record IntentProblemDetailResponse(
        Long problemId,
        String title,
        String problemType,
        String language,
        String author,
        List<String> tags,
        LocalDateTime createdAt,
        String description,
        String content,
        String submitStatus,
        Long submitCount,
        Long solvedCount,
        Double solvedRate,
        LocalDateTime lastSubmittedAt,
        List<CodeHighLight> codeHighLights
) {
    public static IntentProblemDetailResponse from(IntentProblemResult result) {
        return new IntentProblemDetailResponse(
                result.problemId(),
                result.title(),
                result.problemType(),
                result.language(),
                result.authorName(),
                result.tags(),
                result.createdAt(),
                result.description(),
                result.content(),
                result.submitStatus(),
                result.submitCount(),
                result.solvedCount(),
                result.solvedRate(),
                result.lastSubmittedAt(),
                result.highlights().stream()
                        .map(CodeHighLight::from)
                        .toList()
        );
    }

    public record CodeHighLight(
            Integer questionNumber,
            Integer startLine,
            Integer endLine
    ){
        public static CodeHighLight from(IntentProblemResult.Highlight highlight) {
            return new CodeHighLight(
                    highlight.questionNumber(),
                    highlight.startLine(),
                    highlight.endLine()
            );
        }
    }
}
