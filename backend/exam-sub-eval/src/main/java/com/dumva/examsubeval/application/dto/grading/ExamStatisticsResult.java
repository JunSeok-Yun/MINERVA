package com.dumva.examsubeval.application.dto.grading;

import com.dumva.examsubeval.domain.ProblemType;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ExamStatisticsResult {
    private Long examId;
    private Integer totalCandidateCount;
    private Integer submittedCount;
    private Integer passedCount;
    private Integer failedCount;
    private Double averageCorrectProblemCount;
    private List<ProblemStatistics> problemStatistics;

    public static ExamStatisticsResult of(
            Long examId,
            Integer totalCandidateCount,
            Integer submittedCount,
            Integer passedCount,
            Integer failedCount,
            Double averageCorrectProblemCount,
            List<ProblemStatistics> problemStatistics
    ) {
        ExamStatisticsResult result = new ExamStatisticsResult();
        result.examId = examId;
        result.totalCandidateCount = totalCandidateCount;
        result.submittedCount = submittedCount;
        result.passedCount = passedCount;
        result.failedCount = failedCount;
        result.averageCorrectProblemCount = averageCorrectProblemCount;
        result.problemStatistics = problemStatistics;
        return result;
    }

    @Getter
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class ProblemStatistics {
        private Long problemId;
        private String problemTitle;
        private ProblemType problemType;
        private Double averageCorrectQuestionCount;
        private Integer totalQuestionCount;

        public static ProblemStatistics of(
                Long problemId,
                String problemTitle,
                ProblemType problemType,
                Double averageCorrectQuestionCount,
                Integer totalQuestionCount
        ) {
            ProblemStatistics statistics = new ProblemStatistics();
            statistics.problemId = problemId;
            statistics.problemTitle = problemTitle;
            statistics.problemType = problemType;
            statistics.averageCorrectQuestionCount = averageCorrectQuestionCount;
            statistics.totalQuestionCount = totalQuestionCount;
            return statistics;
        }
    }
}
