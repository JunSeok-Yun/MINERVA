package com.dumva.examsubeval.domain.entity.mongo;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CodeReviewComment {

    private Integer questionNumber;
    private Integer startLine;
    private Integer endLine;
    private String comment;

    public static CodeReviewComment of(Integer questionNumber, Integer startLine, Integer endLine, String comment) {
        CodeReviewComment codeReviewComment = new CodeReviewComment();
        codeReviewComment.questionNumber = questionNumber;
        codeReviewComment.startLine = startLine;
        codeReviewComment.endLine = endLine;
        codeReviewComment.comment = comment;
        return codeReviewComment;
    }
}
