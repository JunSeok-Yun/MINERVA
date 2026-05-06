package com.dumva.submissionevaluation.presentation.dto;

import com.dumva.submissionevaluation.application.dto.submission.SubmissionResult;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "PASS한 문제 목록 조회 결과")
public record PassedSubmissionsResponse(
        @Schema(description = "PASS한 문제 목록")
        List<PassedSubmissionItemResponse> submissions
) {
    public static PassedSubmissionsResponse from(SubmissionResult result) {
        return new PassedSubmissionsResponse(
                result.submissions().stream()
                        .map(PassedSubmissionItemResponse::from)
                        .toList()
        );
    }
}
