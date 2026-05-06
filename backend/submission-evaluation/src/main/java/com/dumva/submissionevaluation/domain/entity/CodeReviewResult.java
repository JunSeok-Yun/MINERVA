package com.dumva.submissionevaluation.domain.entity;

import com.dumva.common.entity.BaseTimeEntity;
import io.hypersistence.utils.hibernate.id.Tsid;
import jakarta.persistence.*;
import lombok.*;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "code_review_results")
public class CodeReviewResult extends BaseTimeEntity {

    @Id @Tsid
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submission_id", nullable = false, unique = true)
    private Submission submission;

    private int coreTotalCount;      // 총 핵심 답안 개수
    private int coreFoundCount;      // 학생이 찾은 핵심 답안 개수

    private int answerTotalCount;    // 총 답안 개수
    private int answerFoundCount;    // 학생이 찾은 전체 답안 개수
    private int answerRequiredCount; // 합격 최소 전체 개수

    public static CodeReviewResult of(Submission submission, int coreTotalCount, int coreFoundCount, int answerTotalCount, int answerFoundCount, int answerRequiredCount) {
        CodeReviewResult codeReviewResult = new CodeReviewResult();
        codeReviewResult.submission = submission;
        codeReviewResult.coreTotalCount = coreTotalCount;
        codeReviewResult.coreFoundCount = coreFoundCount;
        codeReviewResult.answerTotalCount = answerTotalCount;
        codeReviewResult.answerFoundCount = answerFoundCount;
        codeReviewResult.answerRequiredCount = answerRequiredCount;
        return codeReviewResult;
    }
}