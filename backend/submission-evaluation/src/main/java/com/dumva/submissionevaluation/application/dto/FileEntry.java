package com.dumva.submissionevaluation.application.dto;

public record FileEntry(
        String path,
        String content
) {
    public static FileEntry of(String path, String content) {
        return new FileEntry(path, content);
    }
}
