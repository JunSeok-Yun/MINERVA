package com.dumva.submissionevaluation.domain.entity;

import com.dumva.common.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "assignment_results")
public class AssignmentResult extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submission_id", nullable = false, unique = true)
    private Submission submission;

    private int testTotalCount;
    private int testPassedCount;

    public static AssignmentResult of (Submission submission, int testTotalCount, int testPassedCount) {
        AssignmentResult assignmentResult = new AssignmentResult();
        assignmentResult.submission = submission;
        assignmentResult.testTotalCount = testTotalCount;
        assignmentResult.testPassedCount = testPassedCount;
        return assignmentResult;
    }
}