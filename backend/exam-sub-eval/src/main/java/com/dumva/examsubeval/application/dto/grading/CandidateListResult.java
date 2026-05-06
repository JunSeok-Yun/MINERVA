package com.dumva.examsubeval.application.dto.grading;

import com.dumva.examsubeval.domain.GradingStatus;
import com.dumva.examsubeval.domain.entity.submission.CandidateExamResult;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CandidateListResult {
    private Long examId;
    private List<CandidateSummary> candidates;

    public static CandidateListResult of(Long examId, List<CandidateExamResult> examResults) {
        CandidateListResult result = new CandidateListResult();
        result.examId = examId;
        result.candidates = examResults.stream()
                .map(CandidateSummary::from)
                .toList();
        return result;
    }

    @Getter
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class CandidateSummary {
        private Long candidateId;
        private String candidateName;
        private String candidateEmail;
        private LocalDateTime submittedAt;
        private Integer correctProblemCount;
        private Integer totalProblemCount;
        private GradingStatus gradingStatus;
        private Boolean passed;

        public static CandidateSummary from(CandidateExamResult examResult) {
            CandidateSummary summary = new CandidateSummary();
            summary.candidateId = examResult.getCandidateId();
            summary.candidateName = examResult.getCandidateName();
            summary.candidateEmail = examResult.getCandidateEmail();
            summary.submittedAt = examResult.getSubmittedAt();
            summary.correctProblemCount = examResult.getCorrectProblemCount();
            summary.totalProblemCount = examResult.getTotalProblemCount();
            summary.gradingStatus = examResult.getGradingStatus();
            summary.passed = examResult.getPassed();
            return summary;
        }
    }
}
