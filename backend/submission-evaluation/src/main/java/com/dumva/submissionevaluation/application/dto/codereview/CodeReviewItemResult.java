package com.dumva.submissionevaluation.application.dto.codereview;

/**
 * 취약점 개별 항목 채점 결과
 * LLM 평가 결과(정답 여부, 평가 코멘트)에
 * 도메인 정보(라인 범위, 핵심 문제 여부)를 결합한 완전한 채점 결과
 *
 * @param matchedAnswerStartLine 의 경우 오답일 경우 null
 */
public record CodeReviewItemResult(
        int userCommentStartLine,
        int userCommentEndLine,
        Integer matchedAnswerStartLine,
        Integer matchedAnswerEndLine,
        boolean isCorrect,
        boolean isCore,
        String llmComment
) {
    public static CodeReviewItemResult of(int userCommentStartLine, int userCommentEndLine, Integer matchedAnswerStartLine, Integer matchedAnswerEndLine, boolean isCorrect, boolean isCore, String llmComment) {
        return new CodeReviewItemResult(userCommentStartLine, userCommentEndLine, matchedAnswerStartLine, matchedAnswerEndLine, isCorrect, isCore, llmComment);
    }
}