package com.dumva.submissionevaluation.application.dto.assignment;

import com.dumva.submissionevaluation.application.dto.FileEntry;
import com.dumva.submissionevaluation.infrastructure.problem.dto.AssignmentSolutionResponse;

import java.util.List;


public record AssignmentSolutionCommand(
        Long problemId,
        String language,
        List<FileEntry> files
) {

    public static AssignmentSolutionCommand from(AssignmentSolutionResponse response) {
        return new AssignmentSolutionCommand(
                response.problemId(),
                response.language().toLowerCase(),
                response.files().stream().map(file -> new FileEntry(file.path(), file.content()))
                        .toList()
        );
    }
}