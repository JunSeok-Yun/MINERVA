package com.dumva.examsubeval.domain.entity.mongo;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 테스트 케이스 채점 결과
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class GradingTestCase {

    private boolean passed;
    private int executionTimeMs;
    private boolean hidden;
    private GradingTestCaseIO io;
}
