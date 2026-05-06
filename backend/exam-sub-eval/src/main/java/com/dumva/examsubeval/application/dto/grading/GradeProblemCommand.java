package com.dumva.examsubeval.application.dto.grading;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class GradeProblemCommand {
    private Long examId;
    private Long candidateId;
    private Long problemId;
    private Integer correctQuestionCount;
    private Integer totalQuestionCount;
    private Boolean passed;
    private Long graderId;

    public static GradeProblemCommand of(
            Long examId,
            Long candidateId,
            Long problemId,
            Integer correctQuestionCount,
            Integer totalQuestionCount,
            Boolean passed,
            Long graderId
    ) {
        GradeProblemCommand command = new GradeProblemCommand();
        command.examId = examId;
        command.candidateId = candidateId;
        command.problemId = problemId;
        command.correctQuestionCount = correctQuestionCount;
        command.totalQuestionCount = totalQuestionCount;
        command.passed = passed;
        command.graderId = graderId;
        return command;
    }
}
