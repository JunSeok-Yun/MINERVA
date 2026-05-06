package com.dumva.submissionevaluation.infrastructure.gms.dto;

import java.util.List;

public record GmsResponse(
        List<Choice> choices
) {
    public record Choice(
            Message message
    ) {}

    public record Message(
            String content
    ) {}
}