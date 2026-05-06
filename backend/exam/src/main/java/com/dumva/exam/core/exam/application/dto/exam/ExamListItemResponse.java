package com.dumva.exam.core.exam.application.dto.exam;

import com.dumva.exam.global.constant.ExamStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public record ExamListItemResponse(
        @JsonProperty("examId")
        Long examId,

        @JsonProperty("examName")
        String examName,

        @JsonProperty("startTime")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime startTime,

        @JsonProperty("endTime")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime endTime,

        @JsonProperty("totalCandidates")
        Integer totalCandidates,

        @JsonProperty("examStatus")
        ExamStatus examStatus,

        @JsonProperty("createdAt")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
        LocalDateTime createdAt,

        @JsonProperty("updatedAt")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
        LocalDateTime updatedAt
) {
}
