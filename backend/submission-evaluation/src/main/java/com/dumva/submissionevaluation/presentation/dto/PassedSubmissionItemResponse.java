package com.dumva.submissionevaluation.presentation.dto;

import com.dumva.submissionevaluation.domain.TestType;
import com.dumva.submissionevaluation.domain.entity.Submission;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "PASS한 문제 항목")
public record PassedSubmissionItemResponse(
        @Schema(description = "제출 ID")
        Long id,

        @Schema(description = "제출 번호")
        Long submissionNo,

        @Schema(description = "제출 데이터 ID (제출 상세 조회를 위한 ID)")
        String submissionDataId,

        @Schema(description = "문제 ID")
        Long problemId,

        @Schema(description = "테스트 타입")
        TestType testType,

        @Schema(description = "평가 결과")
        Submission.EvaluationResult evaluationResult,

        @Schema(description = "제출 날짜")
        LocalDateTime submittedAt
) {
    public static PassedSubmissionItemResponse from(Submission submission) {
        return new PassedSubmissionItemResponse(
                submission.getId(),
                submission.getSubmissionNo(),
                submission.getSubmissionDataId(),
                submission.getProblemId(),
                submission.getTestType(),
                submission.getEvaluationResult(),
                submission.getCreatedAt()
        );
    }
}
