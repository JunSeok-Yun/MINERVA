package com.dumva.examsubeval.presentation.dto.grading;

import com.dumva.examsubeval.application.dto.grading.CandidateListResult;
import com.dumva.examsubeval.domain.GradingStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Schema(description = "응시자 목록 응답")
public class CandidateListResponse {

    @Schema(description = "시험 ID", example = "1")
    private Long examId;

    @Schema(description = "응시자 목록")
    private List<CandidateSummary> candidates;

    public static CandidateListResponse from(CandidateListResult result) {
        CandidateListResponse response = new CandidateListResponse();
        response.examId = result.getExamId();
        response.candidates = result.getCandidates().stream()
                .map(CandidateSummary::from)
                .toList();
        return response;
    }

    @Getter
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    @Schema(description = "응시자 요약 정보")
    public static class CandidateSummary {

        @Schema(description = "응시자 ID", example = "10001")
        private Long candidateId;

        @Schema(description = "응시자 이름", example = "강동현")
        private String candidateName;

        @Schema(description = "응시자 이메일", example = "donghyun.kang@example.com")
        private String candidateEmail;

        @Schema(description = "제출 시간", example = "2025-11-13T11:45:20")
        private LocalDateTime submittedAt;

        @Schema(description = "정답 문제 개수", example = "1")
        private Integer correctProblemCount;

        @Schema(description = "전체 문제 개수", example = "4")
        private Integer totalProblemCount;

        @Schema(description = "채점 상태", example = "GRADING")
        private GradingStatus gradingStatus;

        @Schema(description = "합격 여부", example = "true")
        private Boolean passed;

        public static CandidateSummary from(CandidateListResult.CandidateSummary summary) {
            CandidateSummary response = new CandidateSummary();
            response.candidateId = summary.getCandidateId();
            response.candidateName = summary.getCandidateName();
            response.candidateEmail = summary.getCandidateEmail();
            response.submittedAt = summary.getSubmittedAt();
            response.correctProblemCount = summary.getCorrectProblemCount();
            response.totalProblemCount = summary.getTotalProblemCount();
            response.gradingStatus = summary.getGradingStatus();
            response.passed = summary.getPassed();
            return response;
        }
    }
}
