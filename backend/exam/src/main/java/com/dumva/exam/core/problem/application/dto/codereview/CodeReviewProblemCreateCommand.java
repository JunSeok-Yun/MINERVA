package com.dumva.exam.core.problem.application.dto.codereview;

import com.dumva.exam.core.problem.application.dto.ProblemRequest;
import com.dumva.exam.global.constant.ProblemType;

import java.util.List;

public record CodeReviewProblemCreateCommand(
        Integer problemNo,
        ProblemType problemType,
        String title,
        String description,
        String content,
        String language,
        List<CodeReviewAnswerCommand> answers
)implements ProblemRequest {
}
