package com.dumva.examsubeval.presentation.dto.grading;

import com.dumva.examsubeval.application.dto.grading.ExamStatisticsResult;
import com.dumva.examsubeval.domain.ProblemType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Schema(description = "시험 통계 응답")
public class ExamStatisticsResponse {

    @Schema(description = "시험 ID", example = "1")
    private Long examId;

    @Schema(description = "총 응시자 수", example = "50")
    private Integer totalCandidateCount;

    @Schema(description = "제출자 수", example = "48")
    private Integer submittedCount;

    @Schema(description = "합격자 수", example = "32")
    private Integer passedCount;

    @Schema(description = "불합격자 수", example = "16")
    private Integer failedCount;

    @Schema(description = "평균 정답 문제 수", example = "2.5")
    private Double averageCorrectProblemCount;

    @Schema(description = "문제별 통계")
    private List<ProblemStatistics> problemStatistics;

    public static ExamStatisticsResponse from(ExamStatisticsResult result) {
        ExamStatisticsResponse response = new ExamStatisticsResponse();
        response.examId = result.getExamId();
        response.totalCandidateCount = result.getTotalCandidateCount();
        response.submittedCount = result.getSubmittedCount();
        response.passedCount = result.getPassedCount();
        response.failedCount = result.getFailedCount();
        response.averageCorrectProblemCount = result.getAverageCorrectProblemCount();
        response.problemStatistics = result.getProblemStatistics().stream()
                .map(ProblemStatistics::from)
                .toList();
        return response;
    }

    @Getter
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    @Schema(description = "문제별 통계")
    public static class ProblemStatistics {

        @Schema(description = "문제 ID", example = "1")
        private Long problemId;

        @Schema(description = "문제 제목", example = "코드 리뷰 문제")
        private String problemTitle;

        @Schema(description = "문제 유형 (CODE_REVIEW, INTENT는 질문 개수 / ASSIGNMENT, DEBUG는 테스트케이스 개수)",
                example = "CODE_REVIEW")
        private ProblemType problemType;

        @Schema(description = "평균 정답 개수", example = "3.5")
        private Double averageCorrectQuestionCount;

        @Schema(description = "전체 질문/테스트케이스 개수 (CODE_REVIEW, INTENT는 질문 개수 / ASSIGNMENT, DEBUG는 테스트케이스 개수)",
                example = "5")
        private Integer totalQuestionCount;

        public static ProblemStatistics from(ExamStatisticsResult.ProblemStatistics statistics) {
            ProblemStatistics response = new ProblemStatistics();
            response.problemId = statistics.getProblemId();
            response.problemTitle = statistics.getProblemTitle();
            response.problemType = statistics.getProblemType();
            response.averageCorrectQuestionCount = statistics.getAverageCorrectQuestionCount();
            response.totalQuestionCount = statistics.getTotalQuestionCount();
            return response;
        }
    }
}
