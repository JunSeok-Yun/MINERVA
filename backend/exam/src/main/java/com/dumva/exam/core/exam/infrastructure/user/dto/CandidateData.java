package com.dumva.exam.core.exam.infrastructure.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record CandidateData(
        @JsonProperty("candidates")
        List<Candidate> candidates
) {
}
