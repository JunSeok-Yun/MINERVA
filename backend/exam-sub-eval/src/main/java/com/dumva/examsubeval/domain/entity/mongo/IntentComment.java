package com.dumva.examsubeval.domain.entity.mongo;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IntentComment {

    private Integer questionNumber;
    private Integer startLine;
    private Integer endLine;
    private String comment;

    // 정답용 (초기화 시, 하이라이트 포함)
    public static IntentComment of(Integer questionNumber, Integer startLine, Integer endLine, String comment) {
        IntentComment intentComment = new IntentComment();
        intentComment.questionNumber = questionNumber;
        intentComment.startLine = startLine;
        intentComment.endLine = endLine;
        intentComment.comment = comment;
        return intentComment;
    }

    // 사용자 제출용 (하이라이트 없음)
    public static IntentComment of(Integer questionNumber, String comment) {
        IntentComment intentComment = new IntentComment();
        intentComment.questionNumber = questionNumber;
        intentComment.comment = comment;
        return intentComment;
    }
}
