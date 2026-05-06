package com.dumva.examsubeval.presentation.dto.history;

import com.dumva.examsubeval.domain.entity.mongo.GradingResult;
import com.dumva.examsubeval.domain.entity.mongo.GradingTestCase;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Schema(description = "제한된 채점 결과 (passed 필드 제외)")
public class LimitedGradingResult {
    @Schema(description = "부분 통과 여부 (디버깅 테스트 한정)", example = "true")
    private boolean partialPassed;

    @Schema(description = "전체 테스트 케이스 수", example = "10")
    private int totalCount;

    @Schema(description = "정답 테스트 케이스 수", example = "7")
    private int totalCorrectCount;

    @Schema(description = "채점 테스트 케이스 목록")
    private List<GradingTestCase> testCases;

    public static LimitedGradingResult from(GradingResult original) {
        LimitedGradingResult result = new LimitedGradingResult();
        result.partialPassed = original.isPartialPassed();
        result.totalCount = original.getTotalCount();
        result.totalCorrectCount = original.getTotalCorrectCount();
        result.testCases = original.getTestCases();
        return result;
    }
}
