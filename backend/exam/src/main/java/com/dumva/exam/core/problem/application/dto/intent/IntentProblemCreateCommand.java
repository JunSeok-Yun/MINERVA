package com.dumva.exam.core.problem.application.dto.intent;

import com.dumva.exam.core.problem.application.dto.ProblemRequest;
import com.dumva.exam.global.constant.ProblemType;

import java.util.List;

public record IntentProblemCreateCommand(
        Integer problemNo,
        ProblemType problemType,
        String title,
        String description,
        String content,
        String language,
        List<IntentQuestionAnswerCommand> answers
) implements ProblemRequest {
}
