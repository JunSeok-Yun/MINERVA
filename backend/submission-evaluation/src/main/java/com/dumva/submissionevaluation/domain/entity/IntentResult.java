package com.dumva.submissionevaluation.domain.entity;

import com.dumva.common.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "intent_results")
public class IntentResult extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submission_id", nullable = false, unique = true)
    private Submission submission;

    private int questionTotalCount;
    private int questionCorrectCount;

    public static IntentResult of(Submission submission, int questionTotalCount, int questionCorrectCount) {
        IntentResult intentResult = new IntentResult();
        intentResult.setSubmission(submission);
        intentResult.setQuestionTotalCount(questionTotalCount);
        intentResult.setQuestionCorrectCount(questionCorrectCount);
        return intentResult;
    }
}