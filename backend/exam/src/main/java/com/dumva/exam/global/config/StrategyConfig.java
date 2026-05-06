package com.dumva.exam.global.config;

import com.dumva.exam.core.problem.application.ProblemSaveStrategy;
import com.dumva.exam.core.problem.application.dto.assignment.AssignmentProblemSaveStrategy;
import com.dumva.exam.core.problem.application.dto.codereview.CodeReviewProblemSaveStrategy;
import com.dumva.exam.core.problem.application.dto.debugging.DebuggingProblemSaveStrategy;
import com.dumva.exam.core.problem.application.dto.intent.IntentProblemSaveStrategy;
import com.dumva.exam.global.constant.ProblemType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class StrategyConfig {
    @Bean
    public Map<ProblemType, ProblemSaveStrategy> problemSaveStrategies(
            AssignmentProblemSaveStrategy assignmentStrategy,
            DebuggingProblemSaveStrategy debuggingStrategy,
            CodeReviewProblemSaveStrategy codeReviewStrategy,
            IntentProblemSaveStrategy intentStrategy
    ) {
        return Map.of(
                ProblemType.ASSIGNMENT, assignmentStrategy,
                ProblemType.DEBUGGING, debuggingStrategy,
                ProblemType.CODE_REVIEW, codeReviewStrategy,
                ProblemType.INTENT, intentStrategy
        );
    }

}
