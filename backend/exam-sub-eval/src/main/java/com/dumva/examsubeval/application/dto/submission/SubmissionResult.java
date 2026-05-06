package com.dumva.examsubeval.application.dto.submission;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SubmissionResult {
    private String submissionId;
    private Integer submissionNumber;

    public static SubmissionResult of(String submissionId, Integer submissionNumber) {
        SubmissionResult result = new SubmissionResult();
        result.submissionId = submissionId;
        result.submissionNumber = submissionNumber;
        return result;
    }
}