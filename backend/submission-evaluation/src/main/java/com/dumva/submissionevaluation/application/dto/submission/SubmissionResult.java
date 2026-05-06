package com.dumva.submissionevaluation.application.dto.submission;

import com.dumva.submissionevaluation.domain.entity.Submission;

import java.util.List;

public record SubmissionResult(
        List<Submission> submissions
) {
    public static SubmissionResult of(List<Submission> submissions) {
        return new SubmissionResult(submissions);
    }
}
