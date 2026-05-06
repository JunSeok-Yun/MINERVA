package com.dumva.exam.core.problem.application.dto.intent;

import com.dumva.exam.core.problem.application.dto.ProblemResponse;
import com.dumva.exam.global.constant.ProblemType;

import java.util.List;

public record IntentExamProblemResponse(
        Long problemId,
        Integer problemNo,
        String title,
        ProblemType problemType,
        String language,
        String description,
        String content,
        List<HighlightResponse> highlights
) implements ProblemResponse {

    public static IntentExamProblemResponse of(
            Long problemId,
            Integer problemNo,
            String title,
            String language,
            String description,
            String content,
            List<HighlightResponse> highlights
    ) {
        return new IntentExamProblemResponse(
                problemId,
                problemNo,
                title,
                ProblemType.INTENT,
                language,
                description,
                content,
                highlights
        );
    }
}
