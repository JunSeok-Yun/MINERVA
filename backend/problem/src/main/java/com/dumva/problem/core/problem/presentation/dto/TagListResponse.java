package com.dumva.problem.core.problem.presentation.dto;

import java.util.List;

public record TagListResponse(
        List<String> tags
) {
    public static TagListResponse of (List<String> tags) {
        return new TagListResponse(tags);
    }
}
