package com.dumva.examsubeval.application.dto.grading;

import com.dumva.examsubeval.domain.GradingStatus;
import com.dumva.examsubeval.domain.entity.submission.CandidateExamResult;
import com.dumva.examsubeval.domain.entity.submission.ProblemGrading;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class GradeProblemResult {
    private Long problemId;
    private Integer correctQuestionCount;
    private Integer totalQuestionCount;
    private Boolean passed;
    private GradingStatus problemGradingStatus;

    private Integer correctProblemCount;
    private Integer totalProblemCount;
    private GradingStatus examGradingStatus;
    private Boolean examPassed;

    public static GradeProblemResult of(ProblemGrading problemGrading, CandidateExamResult examResult) {
        GradeProblemResult result = new GradeProblemResult();
        result.problemId = problemGrading.getProblemId();
        result.correctQuestionCount = problemGrading.getCorrectQuestionCount();
        result.totalQuestionCount = problemGrading.getTotalQuestionCount();
        result.passed = problemGrading.getPassed();
        result.problemGradingStatus = problemGrading.getGradingStatus();
        result.correctProblemCount = examResult.getCorrectProblemCount();
        result.totalProblemCount = examResult.getTotalProblemCount();
        result.examGradingStatus = examResult.getGradingStatus();
        result.examPassed = examResult.getPassed();
        return result;
    }
}
