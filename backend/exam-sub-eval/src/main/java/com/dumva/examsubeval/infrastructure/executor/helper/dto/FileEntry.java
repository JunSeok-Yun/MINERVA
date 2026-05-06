package com.dumva.examsubeval.infrastructure.executor.helper.dto;

public record FileEntry(
        String path,
        String content
) {
    public static FileEntry convertForExecutor(com.dumva.examsubeval.application.dto.FileEntry fileEntry) {
        return new FileEntry(fileEntry.path(), fileEntry.content());
    }
}
