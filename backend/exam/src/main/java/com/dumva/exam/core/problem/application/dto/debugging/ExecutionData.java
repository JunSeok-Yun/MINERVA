package com.dumva.exam.core.problem.application.dto.debugging;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ExecutionData(
        String input,
        String output,
        @JsonProperty("isHidden")
        boolean isHidden
) {
}
