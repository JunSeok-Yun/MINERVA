package com.dumva.examsubeval.presentation.dto.history;

import com.dumva.examsubeval.domain.ProblemType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "제출 내역 상세 응답")
public interface SubmissionDetailResponse {

    String getId();
    ProblemType getProblemType();
    Integer getSubmissionNumber();
    LocalDateTime getSubmittedAt();

}
