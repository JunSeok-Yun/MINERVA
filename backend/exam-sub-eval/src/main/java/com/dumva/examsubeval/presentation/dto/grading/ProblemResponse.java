package com.dumva.examsubeval.presentation.dto.grading;

import com.dumva.examsubeval.domain.GradingStatus;
import com.dumva.examsubeval.domain.ProblemType;

import java.time.LocalDateTime;

public interface ProblemResponse {
    Long getProblemId();
    String getTitle();
    ProblemType getProblemType();
    String getSubmissionDataId();
    Integer getSubmissionNumber();
    LocalDateTime getSubmittedAt();
    GradingStatus getGradingStatus();
    Boolean getPassed();
    Long getGraderId();
}