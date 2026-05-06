package com.dumva.problem.core.problem.application.dto.codereview;

public record CodeReviewAnswerRequest(
    Integer answerNumber,
    String answer,
    Integer startLine,
    Integer endLine,
    Boolean isCore
) {
    public CodeReviewAnswerRequest {
            if (isCore == null) {
                isCore = false;  // 기본값
            }
        }
    }
