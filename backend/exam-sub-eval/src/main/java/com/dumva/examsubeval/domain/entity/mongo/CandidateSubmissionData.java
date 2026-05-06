package com.dumva.examsubeval.domain.entity.mongo;

import com.dumva.examsubeval.domain.GradingStatus;
import com.dumva.examsubeval.domain.ProblemType;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 응시자 제출물 데이터
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Document(collection = "candidate_submissions")
@CompoundIndex(
        name = "idx_exam_candidate_problem_submission",
        def = "{'examId': 1, 'candidateId': 1, 'problemId': 1, 'submissionNumber': -1}"
)
public class CandidateSubmissionData {

    @Id
    private String id;

    private Long candidateId;

    private String candidateName;

    private String candidateEmail;

    private Long examId;

    private Long problemId;

    private ProblemType problemType;

    private Integer submissionNumber;

    // CODE_REVIEW용
    private List<CodeReviewComment> codeReviewComments;

    // INTENT용
    private List<IntentComment> intentComments;

    // ASSIGNMENT, DEBUG용
    private List<SubmittedFile> submittedFiles;
    private String language;
    private String entryPoint;

    // 채점 관련
    private GradingStatus gradingStatus;
    private GradingResult gradingResult;
    private LocalDateTime gradedAt;

    @CreatedDate
    private LocalDateTime submittedAt;

    public static CandidateSubmissionData createCodeReview(
            Long candidateId,
            String candidateName,
            String candidateEmail,
            Long examId,
            Long problemId,
            Integer submissionNumber,
            List<CodeReviewComment> codeReviewComments
    ) {
        CandidateSubmissionData data = new CandidateSubmissionData();
        data.candidateId = candidateId;
        data.candidateName = candidateName;
        data.candidateEmail = candidateEmail;
        data.examId = examId;
        data.problemId = problemId;
        data.problemType = ProblemType.CODE_REVIEW;
        data.submissionNumber = submissionNumber;
        data.codeReviewComments = codeReviewComments;
        data.submittedAt = LocalDateTime.now();
        return data;
    }

    public static CandidateSubmissionData createIntent(
            Long candidateId,
            String candidateName,
            String candidateEmail,
            Long examId,
            Long problemId,
            Integer submissionNumber,
            List<IntentComment> intentComments
    ) {
        CandidateSubmissionData data = new CandidateSubmissionData();
        data.candidateId = candidateId;
        data.candidateName = candidateName;
        data.candidateEmail = candidateEmail;
        data.examId = examId;
        data.problemId = problemId;
        data.problemType = ProblemType.INTENT;
        data.submissionNumber = submissionNumber;
        data.intentComments = intentComments;
        data.submittedAt = LocalDateTime.now();
        return data;
    }

    public static CandidateSubmissionData createAssignment(
            Long candidateId,
            String candidateName,
            String candidateEmail,
            Long examId,
            Long problemId,
            Integer submissionNumber,
            List<SubmittedFile> submittedFiles,
            String language
    ) {
        CandidateSubmissionData data = new CandidateSubmissionData();
        data.candidateId = candidateId;
        data.candidateName = candidateName;
        data.candidateEmail = candidateEmail;
        data.examId = examId;
        data.problemId = problemId;
        data.problemType = ProblemType.ASSIGNMENT;
        data.submissionNumber = submissionNumber;
        data.submittedFiles = submittedFiles;
        data.language = language;
        data.submittedAt = LocalDateTime.now();
        return data;
    }

    public static CandidateSubmissionData createDebug(
            Long candidateId,
            String candidateName,
            String candidateEmail,
            Long examId,
            Long problemId,
            Integer submissionNumber,
            List<SubmittedFile> submittedFiles,
            String language,
            String entryPoint
    ) {
        CandidateSubmissionData data = new CandidateSubmissionData();
        data.candidateId = candidateId;
        data.candidateName = candidateName;
        data.candidateEmail = candidateEmail;
        data.examId = examId;
        data.problemId = problemId;
        data.problemType = ProblemType.DEBUG;
        data.submissionNumber = submissionNumber;
        data.submittedFiles = submittedFiles;
        data.language = language;
        data.entryPoint = entryPoint;
        data.gradingStatus = GradingStatus.PENDING;
        data.submittedAt = LocalDateTime.now();
        return data;
    }

    /**
     * 채점 결과 업데이트
     */
    public void updateGradingResult(GradingResult gradingResult) {
        this.gradingStatus = GradingStatus.GRADED;
        this.gradingResult = gradingResult;
        this.gradedAt = LocalDateTime.now();
    }

    /**
     * 채점 시작
     */
    public void startGrading() {
        this.gradingStatus = GradingStatus.GRADING;
    }
}
