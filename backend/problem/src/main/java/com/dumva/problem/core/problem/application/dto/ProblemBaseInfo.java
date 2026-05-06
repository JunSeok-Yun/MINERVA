package com.dumva.problem.core.problem.application.dto;

import com.dumva.problem.global.constant.Mode;
import com.dumva.problem.global.constant.ProblemType;
import com.dumva.problem.global.constant.Status;

import java.util.List;

public record ProblemBaseInfo(
        ProblemType problemType,
        Mode problemMode,
        String title,
        String description,
        Status status,
        List<String> tags
    ) {
}
