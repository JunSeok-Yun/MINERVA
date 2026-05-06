package com.dumva.problem.core.problem.domain.repository.projection;

import com.dumva.problem.global.constant.ProblemType;
import com.dumva.problem.global.constant.Status;

import java.time.LocalDateTime;
import java.util.List;

public record ProblemListProjection(
        Long problemId,
        Long problemNo,
        ProblemType problemType,
        String title,
        String description,
        List<String> tags,
        String language,
        Status status,
        LocalDateTime createdAt
) {
}
