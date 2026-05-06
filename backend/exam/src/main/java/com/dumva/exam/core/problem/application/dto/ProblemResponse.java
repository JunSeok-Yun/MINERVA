package com.dumva.exam.core.problem.application.dto;

import com.dumva.exam.core.problem.application.dto.assignment.AssignmentExamProblemResponse;
import com.dumva.exam.core.problem.application.dto.codereview.CodeReviewExamProblemResponse;
import com.dumva.exam.core.problem.application.dto.debugging.DebuggingExamProblemResponse;
import com.dumva.exam.core.problem.application.dto.intent.IntentExamProblemResponse;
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
        @JsonSubTypes.Type(value = AssignmentExamProblemResponse.class, name = "ASSIGNMENT"),
        @JsonSubTypes.Type(value = CodeReviewExamProblemResponse.class, name = "CODE_REVIEW"),
        @JsonSubTypes.Type(value = DebuggingExamProblemResponse.class, name = "DEBUGGING"),
        @JsonSubTypes.Type(value = IntentExamProblemResponse.class, name = "INTENT")
})
public interface ProblemResponse {
    Long problemId();
    Integer problemNo();
    String title();
    ProblemType problemType();
    String language();
    String description();
}

