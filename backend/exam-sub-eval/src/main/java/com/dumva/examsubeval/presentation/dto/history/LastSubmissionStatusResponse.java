package com.dumva.examsubeval.presentation.dto.history;

import com.dumva.examsubeval.domain.ProblemType;
import com.dumva.examsubeval.domain.entity.mongo.CandidateSubmissionData;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "최근 제출 상태 응답")
public record LastSubmissionStatusResponse(
        @Schema(description = "문제 ID", example = "123")
        Long problemId,
        @Schema(description = "문제 유형", example = "ASSIGNMENT")
        ProblemType problemType,
        @Schema(description = "제출 여부", example = "true")
        boolean submitted,
        @Schema(description = "제출 일시 (미제출시 null)")
        LocalDateTime submittedAt,
        @Schema(description = "통과 여부 (DEBUG/ASSIGNMENT만 true/false, CODE_REVIEW/INTENT는 null, 미제출시 null)")
        Boolean passed
) {
    public static LastSubmissionStatusResponse notSubmitted(Long problemId, ProblemType problemType) {
        return new LastSubmissionStatusResponse(
                problemId,
                problemType,
                false,
                null,
                null
        );
    }

    public static LastSubmissionStatusResponse from(CandidateSubmissionData submission) {
        Boolean isPassed = null;
        if (submission.getProblemType() == ProblemType.DEBUG || submission.getProblemType() == ProblemType.ASSIGNMENT) {
            if (submission.getGradingResult() != null) {
                isPassed = submission.getGradingResult().isPassed();
            }
        }

        return new LastSubmissionStatusResponse(
                submission.getProblemId(),
                submission.getProblemType(),
                true,
                submission.getSubmittedAt(),
                isPassed
        );
    }
}
