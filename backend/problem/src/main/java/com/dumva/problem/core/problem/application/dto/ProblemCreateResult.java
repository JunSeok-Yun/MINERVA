package com.dumva.problem.core.problem.application.dto;

import com.dumva.problem.global.constant.ProblemType;

public record ProblemCreateResult(
        Long problemId,
        ProblemType problemType,
        Integer version,
        String title
) {
}
