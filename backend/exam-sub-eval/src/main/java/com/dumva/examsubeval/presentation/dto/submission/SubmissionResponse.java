package com.dumva.examsubeval.presentation.dto.submission;

import com.dumva.examsubeval.application.dto.submission.SubmissionResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Schema(description = "제출 응답")
public class SubmissionResponse {

    @Schema(description = "제출 ID", example = "507f1f77bcf86cd799439011")
    private String submissionId;

    @Schema(description = "제출 번호 (몇 번째 제출인지)", example = "3")
    private Integer submissionNumber;

    public static SubmissionResponse from(SubmissionResult result) {
        SubmissionResponse response = new SubmissionResponse();
        response.submissionId = result.getSubmissionId();
        response.submissionNumber = result.getSubmissionNumber();
        return response;
    }
}
