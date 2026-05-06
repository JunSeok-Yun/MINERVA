package com.dumva.exam.core.exam.application.dto.exam;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record ExamListResponse(
        @JsonProperty("exams")
        List<ExamListItemResponse> exams,

        @JsonProperty("totalCount")
        Integer totalCount
) {
    public static ExamListResponse of(List<ExamListItemResponse> exams) {
        return new ExamListResponse(exams, exams.size());
    }
}
