package com.dumva.submissionevaluation.application.dto.debug;

import com.dumva.submissionevaluation.domain.entity.DebugResult;
import com.dumva.submissionevaluation.domain.entity.Submission;

import java.time.LocalDateTime;

public record DebugSubmissionResult(
        Long submissionId,
        Long submissionNo,
        String userNickname,
        boolean passed,
        int testTotalCount,
        int testPassedCount,
        LocalDateTime createAt,
        int totalExecutionTimeMs,
        int totalMemoryUsedMb
) {

    public static DebugSubmissionResult from(DebugResult result) {
        Submission submission = result.getSubmission();
        boolean passed = submission.getEvaluationResult() == Submission.EvaluationResult.PASS;

        return new DebugSubmissionResult(
                submission.getId(),
                submission.getSubmissionNo(),
                submission.getUserNickname(),
                passed,
                result.getTestTotalCount() != null ? result.getTestTotalCount() : 0,
                result.getTestPassedCount() != null ? result.getTestPassedCount() : 0,
                submission.getCreatedAt(),
                result.getExecutionTimeMs() != null ? result.getExecutionTimeMs() : 0,
                result.getMemoryUsedMb() != null ? result.getMemoryUsedMb() : 0
        );
    }

}
