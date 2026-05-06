package com.dumva.submissionevaluation.presentation.dto;

import com.dumva.submissionevaluation.application.dto.submission.SubmissionResult;
import com.dumva.submissionevaluation.domain.entity.Submission;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "제출물 조회 결과")
public record SubmissionResponse(
        @Schema(description = "제출물 목록")
        List<Submission> submissions
) {
    public static SubmissionResponse from(SubmissionResult result) {
        return new SubmissionResponse(
                result.submissions()
        );
    }
}
