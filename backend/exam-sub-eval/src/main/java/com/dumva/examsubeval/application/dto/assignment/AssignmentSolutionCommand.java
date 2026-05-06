package com.dumva.examsubeval.application.dto.assignment;

import com.dumva.examsubeval.application.dto.FileEntry;
import com.dumva.examsubeval.infrastructure.examploblem.response.AssignmentExamProblem;

import java.util.List;

public record AssignmentSolutionCommand(
        Long problemId,
        String language,
        List<FileEntry> files
) {

    public static AssignmentSolutionCommand from(AssignmentExamProblem response) {
        return new AssignmentSolutionCommand(
                response.problemId(),
                response.language().toLowerCase(),
                response.files().stream().map(file -> new FileEntry(file.path(), file.content()))
                        .toList()
        );
    }
}
