package com.dumva.submissionevaluation.domain.entity.mongo;

import lombok.*;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CodeReviewComment {
    private int questionNumber;
    private int startLine;
    private int endLine;
    private String comment;

    public static CodeReviewComment of(int questionNumber, int startLine, int endLine, String comment) {
        CodeReviewComment codeReviewComment = new CodeReviewComment();
        codeReviewComment.questionNumber = questionNumber;
        codeReviewComment.startLine = startLine;
        codeReviewComment.endLine = endLine;
        codeReviewComment.comment = comment;
        return codeReviewComment;
    }
}