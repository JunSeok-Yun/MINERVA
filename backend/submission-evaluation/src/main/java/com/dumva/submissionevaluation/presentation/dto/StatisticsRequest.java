package com.dumva.submissionevaluation.presentation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record StatisticsRequest(
        @JsonProperty("problemIds")
        List<Long> problemIds
) {
}
