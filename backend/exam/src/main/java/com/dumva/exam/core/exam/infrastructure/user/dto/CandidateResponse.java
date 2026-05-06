package com.dumva.exam.core.exam.infrastructure.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CandidateResponse(
        @JsonProperty("status")
        Integer status,

        @JsonProperty("message")
        String message,

        @JsonProperty("data")
        CandidateData data
) {
    public int getTotalCandidates(){
        if (data == null || data.candidates() == null) {
            return 0;
        }
        return data.candidates().size();
    }
}
