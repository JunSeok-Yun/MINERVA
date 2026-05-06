package com.dumva.problem.core.problem.application.dto.intent;

import com.dumva.problem.core.problem.application.dto.ProblemBaseInfo;

import java.util.List;

public record IntentProblemCreateCommand(
        ProblemBaseInfo baseInfo,
        String content,
        String language,
        List<IntentQuestionAnswerRequest> answers
) {
}
