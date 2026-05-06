package com.dumva.problem.core.problem.presentation.dto.codereview;

import com.dumva.problem.core.problem.application.dto.codereview.CodeReviewProblemResult;

import java.time.LocalDateTime;
import java.util.List;

public record CodeReviewDetailResponse(
        Long problemId,
        String title,
        String problemType,
        String language,
        String author,
        List<String> tag,
        LocalDateTime createdAt,
        String description,
        String content,
        String submitStatus,
        Long submitCount,
        Long solvedCount,
        Double solvedRate,
        LocalDateTime lastSubmittedAt,
        AnswerCount answerCount
) {
    public static CodeReviewDetailResponse from (CodeReviewProblemResult result) {

        AnswerCount count = result.answerCount() == null
                ?null
                : AnswerCount.from(result.answerCount());

        return new CodeReviewDetailResponse(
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
                count
        );
    }

    public record AnswerCount(
            Integer core,
            Integer minor,
            Integer total,
            Integer required
    ){
        public static AnswerCount from (CodeReviewProblemResult.AnswerCount answerCount){
            return new AnswerCount(
                    answerCount.core(),
                    answerCount.minor(),
                    answerCount.total(),
                    answerCount.required()
            );
        }
    }
}
