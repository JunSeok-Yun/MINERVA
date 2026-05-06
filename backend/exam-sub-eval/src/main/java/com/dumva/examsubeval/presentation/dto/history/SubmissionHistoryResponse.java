package com.dumva.examsubeval.presentation.dto.history;

import com.dumva.examsubeval.domain.ProblemType;
import com.dumva.examsubeval.domain.entity.mongo.CandidateSubmissionData;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "제출 내역 응답")
public record SubmissionHistoryResponse(
        List<SubmissionHistoryItem> histories
) {
    public static SubmissionHistoryResponse from(List<CandidateSubmissionData> submissions) {
        return new SubmissionHistoryResponse(
                submissions.stream()
                        .map(SubmissionHistoryItem::from)
                        .toList()
        );
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "제출 내역 항목")
    public record SubmissionHistoryItem(
            @Schema(description = "제출 ID", example = "60f7e6b9c1d2a1001a8d3b1f")
            String id,
            @Schema(description = "문제 유형", example = "CODE_REVIEW")
            ProblemType problemType,
            @Schema(description = "제출 번호", example = "1")
            Integer submissionNumber,
            @Schema(description = "제출 일시")
            LocalDateTime submittedAt,
            @Schema(description = "통과 여부 (DEBUG, ASSIGNMENT 유형만 해당)")
            Boolean passed
    ) {
        public static SubmissionHistoryItem from(CandidateSubmissionData submission) {
            Boolean isPassed = null;
            if (submission.getProblemType() == ProblemType.DEBUG || submission.getProblemType() == ProblemType.ASSIGNMENT) {
                if (submission.getGradingResult() != null) {
                    isPassed = submission.getGradingResult().isPassed();
                }
            }

            return new SubmissionHistoryItem(
                    submission.getId(),
                    submission.getProblemType(),
                    submission.getSubmissionNumber(),
                    submission.getSubmittedAt(),
                    isPassed
            );
        }
    }
}
