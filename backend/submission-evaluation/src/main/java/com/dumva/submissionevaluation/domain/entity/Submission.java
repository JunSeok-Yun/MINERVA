package com.dumva.submissionevaluation.domain.entity;

import com.dumva.common.entity.BaseTimeEntity;
import com.dumva.submissionevaluation.domain.TestType;
import io.hypersistence.utils.hibernate.id.Tsid;
import jakarta.persistence.*;
import lombok.*;

// TODO: Index 걸려있는 거 전체적으로 수정 필요 (DESC 인덱스 고려 필요)
@Getter
@NoArgsConstructor
@Entity
@Table(
        name = "submissions",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_submission_no", columnNames = {"submission_no"})
        },
        indexes = {
                @Index(name = "idx_user_problem_created",
                        columnList = "user_id, problem_id, created_at"),

                @Index(name = "idx_problem_id", columnList = "problem_id"),

                @Index(name = "idx_problem_result",
                        columnList = "problem_id, evaluation_result"),

                @Index(name = "idx_problem_created_submission_desc",
                        columnList = "problem_id, created_at, submission_no")
        }
)
public class Submission extends BaseTimeEntity {

    @Id @Tsid
    private Long id;

    @Column(name = "submission_no", nullable = false)
    private Long submissionNo;

    @Column(name = "submission_data_id", nullable = false)
    private String submissionDataId;

    @Column(name = "problem_id", nullable = false)
    private Long problemId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "user_nickname")
    private String userNickname;

    @Enumerated(EnumType.STRING)
    @Column(name = "test_type", nullable = false)
    private TestType testType;

    @Enumerated(EnumType.STRING)
    @Column(name = "evaluation_result")
    private EvaluationResult evaluationResult;

    // TODO: 추후 결과 속성 추가 안되면 그냥 boolean 으로 바꾸는게 나을지도
    public enum EvaluationResult {
        PASS,
        FAIL
    }

    public static Submission of(Long submissionNo, String submissionDataId, Long problemId, Long userId, String userNickname, TestType testType,
                                EvaluationResult evaluationResult) {
        Submission submission = new Submission();
        submission.submissionNo = submissionNo;
        submission.submissionDataId = submissionDataId;
        submission.problemId = problemId;
        submission.userId = userId;
        submission.userNickname = userNickname;
        submission.testType = testType;
        submission.evaluationResult = evaluationResult;
        return submission;
    }
}
