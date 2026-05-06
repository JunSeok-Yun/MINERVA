package com.dumva.problem.core.problem.application.dto.codereview;


import com.dumva.problem.core.problem.application.dto.ProblemBaseInfo;

import java.util.List;

public record CodeReviewProblemCreateCommand(
        ProblemBaseInfo baseInfo,
        String content,
        String language,
        Integer correctCount,
        List<CodeReviewAnswerRequest> answers
) {
}
