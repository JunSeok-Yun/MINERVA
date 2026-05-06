package com.dumva.problem.core.problem.presentation.dto;

import com.dumva.problem.global.constant.Mode;
import com.dumva.problem.global.constant.ProblemType;
import com.dumva.problem.global.constant.Status;

import java.time.LocalDateTime;
import java.util.List;

public record MyProblemResponse(
        Long problemId,
        Long problemNo,
        String title,
        ProblemType problemType,
        Mode problemMode,
        List<String> tags,
        Status status,
        LocalDateTime createdAt
) {
    public static MyProblemResponse of(
            Long problemId,
            Long problemNo,
            String title,
            ProblemType problemType,
            Mode problemMode,
            List<String> tags,
            Status status,
            LocalDateTime createdAt
    ) {
        return new MyProblemResponse(
                problemId,
                problemNo,
                title,
                problemType,
                problemMode,
                tags,
                status,
                createdAt
        );
    }

}
