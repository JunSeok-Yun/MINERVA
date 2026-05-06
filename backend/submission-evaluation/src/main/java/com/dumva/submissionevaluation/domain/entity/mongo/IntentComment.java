package com.dumva.submissionevaluation.domain.entity.mongo;


import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class IntentComment {
    private int questionNumber;
    private String comment;

    public static IntentComment of(int questionNumber, String comment) {
        IntentComment intentComment = new IntentComment();
        intentComment.questionNumber = questionNumber;
        intentComment.comment = comment;
        return intentComment;
    }
}