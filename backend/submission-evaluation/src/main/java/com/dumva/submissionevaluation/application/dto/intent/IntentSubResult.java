package com.dumva.submissionevaluation.application.dto.intent;

import com.dumva.submissionevaluation.domain.entity.IntentResult;
import com.dumva.submissionevaluation.domain.entity.Submission;

import java.time.LocalDateTime;

public record IntentSubResult(
        Long submissionId,
        Long submissionNo,
        String userNickname,
        int totalCorrectCount,
        boolean passed,
        LocalDateTime createdAt
) {
    public static IntentSubResult of(
            Long submissionId,
            Long submissionNo,
            String userNickname,
            int totalCorrectCount,
            boolean passed,
            LocalDateTime createdAt
    ) {
        return new IntentSubResult(submissionId, submissionNo, userNickname, totalCorrectCount, passed, createdAt);
    }

    public static IntentSubResult from(Submission submission, IntentResult intentResult) {
        boolean passed = submission.getEvaluationResult() == Submission.EvaluationResult.PASS;

        return new IntentSubResult(
                submission.getId(),
                submission.getSubmissionNo(),
                submission.getUserNickname(),
                intentResult.getQuestionCorrectCount(),
                passed,
                submission.getCreatedAt()
        );
    }
}
