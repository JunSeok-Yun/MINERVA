package com.dumva.submissionevaluation.application.dto.codereview;

import com.dumva.submissionevaluation.domain.entity.mongo.CodeReviewComment;

import java.time.LocalDateTime;
import java.util.List;

public record CodeReviewDetailResult(
        List<CodeReviewComment> codeReviewComments,
        LocalDateTime createdAt
) {
    public static CodeReviewDetailResult of(List<CodeReviewComment> codeReviewComments, LocalDateTime createdAt) {
        return new CodeReviewDetailResult(codeReviewComments, createdAt);
    }
}
