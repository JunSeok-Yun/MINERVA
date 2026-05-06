package com.dumva.examsubeval.domain.entity.mongo;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 테스트 케이스 입출력 정보
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class GradingTestCaseIO {

    private String input;
    private String output;
    private String expected;
}
