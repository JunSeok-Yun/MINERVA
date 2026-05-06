package com.dumva.exam.core.problem.application.dto.assignment;

import com.dumva.exam.core.problem.application.FileStructure;
import com.dumva.exam.core.problem.application.dto.ProblemRequest;
import com.dumva.exam.global.constant.ProblemType;

import java.util.List;

public record AssignmentProblemCreateCommand(
        Integer problemNo,
        ProblemType problemType,
        String title,
        String description,
        String language,
        List<FileStructure> fileStructures
)implements ProblemRequest {
}
