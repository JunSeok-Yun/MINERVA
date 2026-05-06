package com.dumva.problem.core.problem.application.dto;

public record FileStructureResponse(
        String filePath,
        String content
) {
    public static FileStructureResponse of(String filePath, String content) {
        return new FileStructureResponse(filePath, content);
    }
}