package com.dumva.submissionevaluation.domain.repository.dto;

/**
 * 사용자의 문제별 제출 상태
 * - problemId: 문제 ID
 * - hasPassed: PASS한 적이 있으면 true, 제출은 했지만 PASS 없으면 false
 */
public record UserProblemStatusDto(
        Long problemId,
        boolean hasPassed
) {
    public UserProblemStatusDto(Long problemId, Long passCount) {
        this(problemId, (passCount != null && passCount > 0));
    }
}