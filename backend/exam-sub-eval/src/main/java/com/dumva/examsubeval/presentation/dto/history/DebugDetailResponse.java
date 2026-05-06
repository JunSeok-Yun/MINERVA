package com.dumva.examsubeval.presentation.dto.history;

import com.dumva.examsubeval.domain.entity.mongo.CandidateSubmissionData;
import com.dumva.examsubeval.domain.entity.mongo.GradingResult;
import com.dumva.examsubeval.domain.entity.mongo.GradingTestCase;
import com.dumva.examsubeval.domain.entity.mongo.SubmittedFile;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Schema(description = "디버깅 제출 상세 내역")
public class DebugDetailResponse {

    @Schema(description = "정답 테스트 케이스 수", example = "7")
    private int totalCorrectCount;

    @Schema(description = "전체 테스트 케이스 수", example = "10")
    private int totalCaseCount;

    @Schema(description = "통과 여부", example = "true")
    private boolean passed;

    @Schema(description = "총 실행 시간 (ms)", example = "1200")
    private long totalExecutionTimeMs;

    @Schema(description = "총 메모리 사용량 (MB)", example = "100.0")
    private double totalMemoryUsedMb;

    @Schema(description = "언어", example = "java")
    private String language;

    @Schema(description = "제출 시간")
    private LocalDateTime submittedAt;

    @Schema(description = "제출 파일 목록")
    private List<SubmittedFile> files;

    public static DebugDetailResponse from(CandidateSubmissionData submission) {
        DebugDetailResponse response = new DebugDetailResponse();
        response.language = submission.getLanguage();
        response.submittedAt = submission.getSubmittedAt();
        response.files = submission.getSubmittedFiles();

        GradingResult gradingResult = submission.getGradingResult();
        
        response.totalCorrectCount = gradingResult.getTotalCorrectCount();
        response.totalCaseCount = gradingResult.getTotalCount();
        response.passed = gradingResult.isPassed();

        List<GradingTestCase> testCases = gradingResult.getTestCases() != null
                                          ? gradingResult.getTestCases()
                                          : Collections.emptyList();

        response.totalExecutionTimeMs = testCases.stream()
                .mapToLong(GradingTestCase::getExecutionTimeMs)
                .sum();

        response.totalMemoryUsedMb = 122.0;

        return response;
    }
}
