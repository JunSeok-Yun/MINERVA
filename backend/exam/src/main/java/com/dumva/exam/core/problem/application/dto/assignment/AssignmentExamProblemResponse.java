package com.dumva.exam.core.problem.application.dto.assignment;

import com.dumva.exam.core.problem.application.FileStructureResponse;
import com.dumva.exam.core.problem.application.dto.ProblemResponse;
import com.dumva.exam.global.constant.ProblemType;

import java.util.List;

public record AssignmentExamProblemResponse(
        Long problemId,
        Integer problemNo,
        String title,
        ProblemType problemType,
        String language,
        String description,
        List<FileStructureResponse> fileStructures

) implements ProblemResponse {
    public static AssignmentExamProblemResponse of(
            Long problemId,
            Integer problemNo,
            String title,
            ProblemType problemType,
            String language,
            String description,
            List<FileStructureResponse> fileStructures
    ) {
        return new AssignmentExamProblemResponse(
                problemId,
                problemNo,
                title,
                problemType,
                language,
                description,
                fileStructures
        );
    }

}
