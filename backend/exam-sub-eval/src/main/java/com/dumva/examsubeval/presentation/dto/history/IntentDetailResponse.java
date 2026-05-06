package com.dumva.examsubeval.presentation.dto.history;

import com.dumva.examsubeval.domain.ProblemType;
import com.dumva.examsubeval.domain.entity.mongo.CandidateSubmissionData;
import com.dumva.examsubeval.domain.entity.mongo.IntentComment;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Schema(description = "의도 파악 제출 상세 내역")
public class IntentDetailResponse implements SubmissionDetailResponse {

    @Schema(description = "제출 ID")
    private String id;

    @Schema(description = "문제 유형", example = "INTENT")
    private ProblemType problemType;

    @Schema(description = "제출 번호", example = "1")
    private Integer submissionNumber;

    @Schema(description = "제출 시간")
    private LocalDateTime submittedAt;

    @Schema(description = "의도 파악 코멘트 목록")
    private List<IntentComment> comments;

    public static IntentDetailResponse from(CandidateSubmissionData submission) {
        IntentDetailResponse response = new IntentDetailResponse();
        response.id = submission.getId();
        response.problemType = submission.getProblemType();
        response.submissionNumber = submission.getSubmissionNumber();
        response.submittedAt = submission.getSubmittedAt();
        response.comments = submission.getIntentComments();
        return response;
    }
}
