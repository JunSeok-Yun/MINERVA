package com.dumva.problem.core.problem.domain.repository.projection;

import com.dumva.problem.global.constant.Mode;
import com.dumva.problem.global.constant.ProblemType;
import com.dumva.problem.global.constant.Status;

import java.time.LocalDateTime;

public record MyProblemProjection(
        Long problemId,
        Long problemNo,
        ProblemType problemType,
        Mode problemMode,
        String title,
        Status status,
        LocalDateTime createdAt

) {
}
