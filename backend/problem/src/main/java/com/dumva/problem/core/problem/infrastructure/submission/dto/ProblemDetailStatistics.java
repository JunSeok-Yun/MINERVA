package com.dumva.problem.core.problem.infrastructure.submission.dto;

import java.time.LocalDateTime;

public record ProblemDetailStatistics(
        Long problemId,
        String submitStatus,        // "UNSOLVED" | "FAIL" | "PASS"
        Long submitCount,           // 총 제출 횟수
        Long solvedCount,           // 총 통과 횟수
        Double solvedRate,          // 정답률
        LocalDateTime lastSubmittedAt // 마지막 제출 시간
) {
    public static ProblemDetailStatistics empty(Long problemId) {
        return new ProblemDetailStatistics(
                problemId,
                "UNSOLVED",
                0L,
                0L,
                0.0,
                null
        );

    }
}
