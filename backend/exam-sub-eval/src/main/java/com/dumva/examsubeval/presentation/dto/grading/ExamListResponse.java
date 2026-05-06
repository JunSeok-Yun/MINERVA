package com.dumva.examsubeval.presentation.dto.grading;

import com.dumva.examsubeval.application.dto.grading.ExamListResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Schema(description = "시험 목록 응답")
public class ExamListResponse {

    @Schema(description = "시험 목록")
    private List<ExamSummary> exams;

    public static ExamListResponse from(ExamListResult result) {
        ExamListResponse response = new ExamListResponse();
        response.exams = result.getExams().stream()
                .map(ExamSummary::from)
                .toList();
        return response;
    }

    @Getter
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    @Schema(description = "시험 요약 정보")
    public static class ExamSummary {

        @Schema(description = "시험 ID", example = "1")
        private Long examId;

        @Schema(description = "시험 제목", example = "2025 상반기 신입 개발자 채용 테스트")
        private String examName;

        @Schema(description = "시험 시작 시간", example = "2025-11-20T09:00:00Z")
        private LocalDateTime startTime;

        @Schema(description = "시험 종료 시간", example = "2025-11-25T14:30:00Z")
        private LocalDateTime endTime;

        @Schema(description = "총 응시자 수", example = "156")
        private Integer totalCandidates;

        @Schema(description = "채점 완료된 응시자 수", example = "156")
        private Integer gradedCandidates;

        @Schema(description = "시험 상태 (GRADING: 채점중, COMPLETED: 완료)", example = "GRADING")
        private String examStatus;

        @Schema(description = "생성 시간", example = "2025-11-20T09:00:00Z")
        private LocalDateTime createdAt;

        @Schema(description = "수정 시간", example = "2025-11-25T14:30:00Z")
        private LocalDateTime updatedAt;

        public static ExamSummary from(ExamListResult.ExamSummary summary) {
            ExamSummary response = new ExamSummary();
            response.examId = summary.getExamId();
            response.examName = summary.getExamName();
            response.startTime = summary.getStartTime();
            response.endTime = summary.getEndTime();
            response.totalCandidates = summary.getTotalCandidates();
            response.gradedCandidates = summary.getGradedCandidates();
            response.examStatus = summary.getExamStatus();
            response.createdAt = summary.getCreatedAt();
            response.updatedAt = summary.getUpdatedAt();
            return response;
        }
    }
}
