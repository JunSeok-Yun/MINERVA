package com.dumva.exam.core.problem.application.dto;

import com.dumva.exam.core.problem.application.dto.assignment.AssignmentProblemCreateCommand;
import com.dumva.exam.core.problem.application.dto.codereview.CodeReviewProblemCreateCommand;
import com.dumva.exam.core.problem.application.dto.debugging.DebuggingProblemCreateCommand;
import com.dumva.exam.core.problem.application.dto.intent.IntentProblemCreateCommand;
import com.dumva.exam.global.constant.ProblemType;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "problemType",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = AssignmentProblemCreateCommand.class, name = "ASSIGNMENT"),
        @JsonSubTypes.Type(value = DebuggingProblemCreateCommand.class, name = "DEBUGGING"),
        @JsonSubTypes.Type(value = CodeReviewProblemCreateCommand.class, name = "CODE_REVIEW"),
        @JsonSubTypes.Type(value = IntentProblemCreateCommand.class, name = "INTENT")
})
public interface ProblemRequest {
    Integer problemNo();
    ProblemType problemType();
    String title();
    String description();
}
