package com.dumva.examsubeval.domain.entity.submission;

import com.dumva.common.entity.BaseTimeEntity;
import com.dumva.examsubeval.domain.GradingStatus;
import com.dumva.examsubeval.domain.ProblemType;
import io.hypersistence.utils.hibernate.id.Tsid;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 문제별 채점 정보
 * 시험 응시자의 문제별 채점 결과
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(
        name = "problem_gradings",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_candidate_exam_problem",
                        columnNames = {"candidate_id", "exam_id", "problem_id"}
                )
        },
        indexes = {
                @Index(name = "idx_problem_grading_exam_id", columnList = "exam_id"),
                @Index(name = "idx_problem_grading_candidate_exam", columnList = "candidate_id, exam_id"),
                @Index(name = "idx_problem_grading_exam_problem", columnList = "exam_id, problem_id")
        }
)
public class ProblemGrading extends BaseTimeEntity {

    @Id
    @Tsid
    private Long id;

    @Embedded
    private CandidateInfo candidateInfo;

    @Column(name = "exam_id", nullable = false)
    private Long examId;

    @Column(name = "problem_id", nullable = false)
    private Long problemId;

    @Enumerated(EnumType.STRING)
    @Column(name = "problem_type", nullable = false, length = 50)
    private ProblemType problemType;

    @Column(name = "submission_data_id", nullable = false)
    private String submissionDataId;

    @Column(name = "correct_question_count")
    private Integer correctQuestionCount;

    @Column(name = "total_question_count")
    private Integer totalQuestionCount;

    @Embedded
    private GradingInfo gradingInfo;

    @Column(name = "grader_id")
    private Long graderId;

    public static ProblemGrading of(
            Long candidateId,
            String candidateName,
            String candidateEmail,
            Long examId,
            Long problemId,
            ProblemType problemType,
            String submissionDataId,
            Integer totalQuestionCount,
            LocalDateTime submittedAt
    ) {
        ProblemGrading grading = new ProblemGrading();
        grading.candidateInfo = new CandidateInfo(candidateId, candidateName, candidateEmail);
        grading.examId = examId;
        grading.problemId = problemId;
        grading.problemType = problemType;
        grading.submissionDataId = submissionDataId;
        grading.totalQuestionCount = totalQuestionCount;
        grading.gradingInfo = GradingInfo.init(submittedAt);
        return grading;
    }

    public void updateGrading(
            Integer correctQuestionCount,
            Boolean passed,
            Long graderId
    ) {
        this.correctQuestionCount = correctQuestionCount;
        this.graderId = graderId;
        this.gradingInfo.update(GradingStatus.GRADED, passed);
    }

    public Long getCandidateId() {
        return candidateInfo.getCandidateId();
    }

    public String getCandidateName() {
        return candidateInfo.getCandidateName();
    }

    public String getCandidateEmail() {
        return candidateInfo.getCandidateEmail();
    }

    public GradingStatus getGradingStatus() {
        return gradingInfo.getGradingStatus();
    }

    public Boolean getPassed() {
        return gradingInfo.getPassed();
    }

    public LocalDateTime getSubmittedAt() {
        return gradingInfo.getSubmittedAt();
    }
}
