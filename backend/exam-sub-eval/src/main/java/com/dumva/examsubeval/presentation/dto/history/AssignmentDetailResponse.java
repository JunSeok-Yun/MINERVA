package com.dumva.examsubeval.presentation.dto.history;

import com.dumva.examsubeval.domain.entity.mongo.CandidateSubmissionData;
import com.dumva.examsubeval.domain.entity.mongo.GradingResult;
import com.dumva.examsubeval.domain.entity.mongo.SubmittedFile;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Schema(description = "과제 제출 상세 내역")
public class AssignmentDetailResponse {

    @Schema(description = "제출 시간")
    private LocalDateTime submittedAt;

    @Schema(description = "정답 테스트 케이스 수", example = "7")
    private int totalCorrectCount;

    @Schema(description = "전체 테스트 케이스 수", example = "10")
    private int totalCaseCount;

    @Schema(description = "통과 여부", example = "true")
    private boolean passed;

    @Schema(description = "언어", example = "java")
    private String language;

    @Schema(description = "제출 파일 목록")
    private List<SubmittedFile> files;

    public static AssignmentDetailResponse from(CandidateSubmissionData submission) {
        AssignmentDetailResponse response = new AssignmentDetailResponse();
        response.submittedAt = submission.getSubmittedAt();
        response.language = submission.getLanguage();
        response.files = submission.getSubmittedFiles();

        GradingResult gradingResult = submission.getGradingResult();
        
        response.totalCorrectCount = gradingResult.getTotalCorrectCount();
        response.totalCaseCount = gradingResult.getTotalCount();
        response.passed = gradingResult.isPassed();

        return response;
    }
}
