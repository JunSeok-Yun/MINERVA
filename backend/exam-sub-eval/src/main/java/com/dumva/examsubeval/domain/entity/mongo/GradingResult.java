package com.dumva.examsubeval.domain.entity.mongo;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 채점 결과 (DEBUG, ASSIGNMENT용)
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class GradingResult {
    private boolean partialPassed; // 디버깅 테스트 한정 (오픈 테케만 맞은 경우를 저장), 나머지 테스트는 pass랑 똑같이 저장
    private boolean passed;
    private int totalCount;
    private int totalCorrectCount;
    private List<GradingTestCase> testCases;

    public static GradingResult of(
            boolean passed,
            int totalCount,
            int totalCorrectCount,
            List<GradingTestCase> testCases
    ) {
        // return new GradingResult(passed, totalCount, totalCorrectCount, testCases) -> 원래 이거였는데, 수정
        return new GradingResult(passed, passed, totalCount, totalCorrectCount, testCases);
    }
}
