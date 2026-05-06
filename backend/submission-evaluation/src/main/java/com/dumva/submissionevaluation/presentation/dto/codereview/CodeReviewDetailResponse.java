package com.dumva.submissionevaluation.presentation.dto.codereview;

import com.dumva.submissionevaluation.application.dto.codereview.CodeReviewDetailResult;

import java.time.LocalDateTime;
import java.util.List;

public record CodeReviewDetailResponse(
        List<CodeReviewComment> codeReviewComments,
        LocalDateTime submittedAt
) {
    public static CodeReviewDetailResponse of(List<CodeReviewComment> codeReviewComments, LocalDateTime submittedAt) {
        return new CodeReviewDetailResponse(codeReviewComments, submittedAt);
    }

    public static CodeReviewDetailResponse from(CodeReviewDetailResult result) {
        List<CodeReviewComment> comments = result.codeReviewComments().stream()
                .map(codeReviewComment -> CodeReviewComment.of(
                        codeReviewComment.getQuestionNumber(),
                        codeReviewComment.getStartLine(),
                        codeReviewComment.getEndLine(),
                        codeReviewComment.getComment()
                ))
                .toList();
        return CodeReviewDetailResponse.of(comments, result.createdAt());
    }

    public record CodeReviewComment(
            int questionNumber,
            int startLine,
            int endLine,
            String comment
    ) {
        public static CodeReviewComment of(int questionNumber, int startLine, int endLine, String comment) {
            return new CodeReviewComment(questionNumber, startLine, endLine, comment);
        }
    }
}
