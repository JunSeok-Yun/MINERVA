package com.dumva.submissionevaluation.application.dto.codereview;

import com.dumva.submissionevaluation.domain.entity.mongo.CodeReviewComment;

public record UserCodeReviewCommand(
        int questionNumber,
        int startLine,
        int endLine,
        String comment
) {
    public static UserCodeReviewCommand of(int questionNumber, int startLine, int endLine, String comment) {
        return new UserCodeReviewCommand(questionNumber, startLine, endLine, comment);
    }

    public CodeReviewComment toComment() {
        return CodeReviewComment.of(
                this.questionNumber,
                this.startLine,
                this.endLine,
                this.comment
        );
    }
}