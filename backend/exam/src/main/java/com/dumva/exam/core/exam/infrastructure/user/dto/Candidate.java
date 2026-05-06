package com.dumva.exam.core.exam.infrastructure.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Candidate(
        @JsonProperty("name")
        String name,

        @JsonProperty("email")
        String email
) {
}
