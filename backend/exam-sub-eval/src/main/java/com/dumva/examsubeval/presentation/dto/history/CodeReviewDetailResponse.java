package com.dumva.examsubeval.presentation.dto.history;

import com.dumva.examsubeval.domain.ProblemType;
import com.dumva.examsubeval.domain.entity.mongo.CandidateSubmissionData;
import com.dumva.examsubeval.domain.entity.mongo.CodeReviewComment;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Schema(description = "코드 리뷰 제출 상세 내역")
public class CodeReviewDetailResponse implements SubmissionDetailResponse {

    @Schema(description = "제출 ID")
    private String id;

    @Schema(description = "문제 유형", example = "CODE_REVIEW")
    private ProblemType problemType;

    @Schema(description = "제출 번호", example = "1")
    private Integer submissionNumber;

    @Schema(description = "제출 시간")
    private LocalDateTime submittedAt;

    @Schema(description = "코드 리뷰 코멘트 목록")
    private List<CodeReviewComment> comments;

    public static CodeReviewDetailResponse from(CandidateSubmissionData submission) {
        CodeReviewDetailResponse response = new CodeReviewDetailResponse();
        response.id = submission.getId();
        response.problemType = submission.getProblemType();
        response.submissionNumber = submission.getSubmissionNumber();
        response.submittedAt = submission.getSubmittedAt();
        response.comments = submission.getCodeReviewComments();
        return response;
    }
}
