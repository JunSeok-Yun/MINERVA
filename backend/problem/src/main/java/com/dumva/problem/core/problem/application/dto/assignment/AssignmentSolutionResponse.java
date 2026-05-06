package com.dumva.problem.core.problem.application.dto.assignment;

import com.dumva.problem.core.problem.application.dto.FileEntry;

import java.util.List;

public record AssignmentSolutionResponse(
        Long problemId,
        String language,
        List<FileEntry> files
) {
    public static AssignmentSolutionResponse of(
            Long problemId,
            String language,
            List<FileEntry> files
    ) {
        return new AssignmentSolutionResponse(problemId, language, files);
    }

}
