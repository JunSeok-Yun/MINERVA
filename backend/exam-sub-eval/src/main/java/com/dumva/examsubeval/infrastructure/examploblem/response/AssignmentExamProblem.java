package com.dumva.examsubeval.infrastructure.examploblem.response;

import java.util.List;

public record AssignmentExamProblem(
        Long problemId,
        String language,
        List<FileEntry> files
) {
    public record FileEntry(
            String path,
            String content
    ) { }
}
