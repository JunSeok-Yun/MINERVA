package com.dumva.exam.core.problem.application.dto.codereview;

import com.dumva.exam.core.problem.application.dto.ProblemResponse;
import com.dumva.exam.global.constant.ProblemType;

public record CodeReviewExamProblemResponse(
        Long problemId,
        Integer problemNo,
        String title,
        ProblemType problemType,
        String language,
        String description,
        String content
) implements ProblemResponse {

    public static CodeReviewExamProblemResponse of(
            Long problemId,
            Integer problemNo,
            String title,
            String language,
            String description,
            String content
    ) {
        return new CodeReviewExamProblemResponse(
                problemId,
                problemNo,
                title,
                ProblemType.CODE_REVIEW,
                language,
                description,
                content
        );
    }
}
