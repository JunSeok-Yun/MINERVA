package com.dumva.exam.core.exam.infrastructure.grading.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ExamFileStructure(
        @JsonProperty("path")
        String path,

        @JsonProperty("content")
        String content
) {
}
