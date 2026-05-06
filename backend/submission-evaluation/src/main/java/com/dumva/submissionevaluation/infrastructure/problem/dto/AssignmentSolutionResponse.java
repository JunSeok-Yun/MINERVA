package com.dumva.submissionevaluation.infrastructure.problem.dto;

import java.util.List;

/**
 * Problem 서비스로부터 받아오는 과제 테스트 응답
 */
public record AssignmentSolutionResponse(
        Long problemId,
        String language,
        List<FileEntry> files
) {
    public record FileEntry(
            String path,
            String content
    ) { }
}