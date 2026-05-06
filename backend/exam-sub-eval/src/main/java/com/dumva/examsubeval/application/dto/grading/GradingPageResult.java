package com.dumva.examsubeval.application.dto.grading;

import com.dumva.examsubeval.domain.GradingStatus;
import com.dumva.examsubeval.domain.ProblemType;
import com.dumva.examsubeval.domain.entity.mongo.*;
import com.dumva.examsubeval.domain.entity.submission.ProblemGrading;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class GradingPageResult {
    private Long examId;
    private Long candidateId;
    private String candidateName;
    private String candidateEmail;
    private List<ProblemGradingData> problems;

    public static GradingPageResult of(
            Long examId,
            Long candidateId,
            String candidateName,
            String candidateEmail,
            List<ProblemGradingData> problems
    ) {
        GradingPageResult result = new GradingPageResult();
        result.examId = examId;
        result.candidateId = candidateId;
        result.candidateName = candidateName;
        result.candidateEmail = candidateEmail;
        result.problems = problems;
        return result;
    }

    @Getter
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class ProblemGradingData {
        private Long problemId;
        private String title;
        private ProblemType problemType;
        private Integer totalQuestionCount;

        // 문제 정보 및 정답 정보 (스냅샷)
        private String problemCode;  // CODE_REVIEW, INTENT용 문제 원본 코드
        private List<CodeReviewComment> solutionReviews;
        private List<IntentComment> solutionIntentComments;
        private List<SubmittedFile> solutionFiles;
        private String language;
        private String solutionEntryPoint;

        // 응시자 제출 정보
        private String submissionDataId;
        private Integer submissionNumber;
        private List<CodeReviewComment> candidateCodeReviewComments;
        private List<IntentComment> candidateIntentComments;
        private List<SubmittedFile> candidateSubmittedFiles;
        private String candidateLanguage;
        private String candidateEntryPoint;
        private LocalDateTime submittedAt;

        // 채점 정보
        private GradingStatus gradingStatus;
        private Integer correctQuestionCount;
        private Boolean passed;
        private Long graderId;
        private GradingResult gradingResult;

        /**
         * Entity들로부터 ProblemGradingData 생성 (팩토리 메서드)
         */
        public static ProblemGradingData from(
                ExamSnapshot snapshot,
                CandidateSubmissionData submission,
                ProblemGrading grading
        ) {
            return of(
                    snapshot.getProblemId(),
                    snapshot.getTitle(),
                    snapshot.getProblemType(),
                    snapshot.getTotalQuestionCount(),
                    snapshot.getProblemCode(),
                    snapshot.getSolutionReviews(),
                    snapshot.getSolutionIntentComments(),
                    snapshot.getSolutionFiles(),
                    snapshot.getLanguage(),
                    snapshot.getSolutionEntryPoint(),
                    submission != null ? submission.getId() : null,
                    submission != null ? submission.getSubmissionNumber() : null,
                    submission != null ? submission.getCodeReviewComments() : null,
                    submission != null ? submission.getIntentComments() : null,
                    submission != null ? submission.getSubmittedFiles() : null,
                    submission != null ? submission.getLanguage() : null,
                    submission != null ? submission.getEntryPoint() : null,
                    submission != null ? submission.getSubmittedAt() : null,
                    grading != null ? grading.getGradingStatus() : GradingStatus.PENDING,
                    grading != null ? grading.getCorrectQuestionCount() : null,
                    grading != null ? grading.getPassed() : null,
                    grading != null ? grading.getGraderId() : null,
                    submission != null ? submission.getGradingResult() : null
            );
        }

        public static ProblemGradingData of(
                Long problemId,
                String title,
                ProblemType problemType,
                Integer totalQuestionCount,
                String problemCode,
                List<CodeReviewComment> solutionReviews,
                List<IntentComment> solutionIntentComments,
                List<SubmittedFile> solutionFiles,
                String language,
                String solutionEntryPoint,
                String submissionDataId,
                Integer submissionNumber,
                List<CodeReviewComment> candidateCodeReviewComments,
                List<IntentComment> candidateIntentComments,
                List<SubmittedFile> candidateSubmittedFiles,
                String candidateLanguage,
                String candidateEntryPoint,
                LocalDateTime submittedAt,
                GradingStatus gradingStatus,
                Integer correctQuestionCount,
                Boolean passed,
                Long graderId,
                GradingResult gradingResult
        ) {
            ProblemGradingData data = new ProblemGradingData();
            data.problemId = problemId;
            data.title = title;
            data.problemType = problemType;
            data.totalQuestionCount = totalQuestionCount;
            data.problemCode = problemCode;
            data.solutionReviews = solutionReviews;
            data.solutionIntentComments = solutionIntentComments;
            data.solutionFiles = solutionFiles;
            data.language = language;
            data.solutionEntryPoint = solutionEntryPoint;
            data.submissionDataId = submissionDataId;
            data.submissionNumber = submissionNumber;
            data.candidateCodeReviewComments = candidateCodeReviewComments;
            data.candidateIntentComments = candidateIntentComments;
            data.candidateSubmittedFiles = candidateSubmittedFiles;
            data.candidateLanguage = candidateLanguage;
            data.candidateEntryPoint = candidateEntryPoint;
            data.submittedAt = submittedAt;
            data.gradingStatus = gradingStatus;
            data.correctQuestionCount = correctQuestionCount;
            data.passed = passed;
            data.graderId = graderId;
            data.gradingResult = gradingResult;
            return data;
        }
    }
}
