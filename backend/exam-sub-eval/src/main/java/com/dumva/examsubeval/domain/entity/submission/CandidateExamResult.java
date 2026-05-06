package com.dumva.examsubeval.domain.entity.submission;

import com.dumva.common.entity.BaseTimeEntity;
import com.dumva.examsubeval.domain.GradingStatus;
import io.hypersistence.utils.hibernate.id.Tsid;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 응시자의 시험 전체 결과
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(
        name = "candidate_exam_results",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_candidate_exam",
                        columnNames = {"candidate_id", "exam_id"}
                )
        },
        indexes = {
                @Index(name = "idx_candidate_exam_result_exam_id", columnList = "exam_id"),
                @Index(name = "idx_candidate_exam_result_candidate_id", columnList = "candidate_id")
        }
)
public class CandidateExamResult extends BaseTimeEntity {

    @Id
    @Tsid
    private Long id;

    @Embedded
    private CandidateInfo candidateInfo;

    @Column(name = "exam_id", nullable = false)
    private Long examId;

    @Column(name = "correct_problem_count")
    private Integer correctProblemCount;

    @Column(name = "total_problem_count", nullable = false)
    private Integer totalProblemCount;

    @Embedded
    private GradingInfo gradingInfo;

    public static CandidateExamResult init(
            Long candidateId,
            String candidateName,
            String candidateEmail,
            Long examId,
            Integer totalProblemCount,
            LocalDateTime submittedAt
    ) {
        CandidateExamResult result = new CandidateExamResult();
        result.candidateInfo = new CandidateInfo(candidateId, candidateName, candidateEmail);
        result.examId = examId;
        result.correctProblemCount = 0;
        result.totalProblemCount = totalProblemCount;
        result.gradingInfo = GradingInfo.init(submittedAt);
        return result;
    }

    public void updateResult(Integer correctProblemCount, GradingStatus gradingStatus, Boolean passed) {
        this.correctProblemCount = correctProblemCount;
        this.gradingInfo.update(gradingStatus, passed);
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
