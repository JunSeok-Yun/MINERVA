package com.dumva.examsubeval.application.dto.assignment;

import com.dumva.examsubeval.application.dto.FileEntry;

import java.util.ArrayList;
import java.util.List;

public record AssignmentExecutionBundle(
        String language,
        List<FileEntry> userFiles,
        List<FileEntry> answerFiles
) {
    public static AssignmentExecutionBundle from(String language, List<FileEntry> users, List<FileEntry> answer) {
        return new AssignmentExecutionBundle(language, users, answer);
    }

    public List<com.dumva.examsubeval.infrastructure.executor.helper.dto.FileEntry> concatFile() {
        List<com.dumva.examsubeval.infrastructure.executor.helper.dto.FileEntry> combinedFiles = new ArrayList<>();
        combinedFiles.addAll(answerFiles.stream().map(com.dumva.examsubeval.infrastructure.executor.helper.dto.FileEntry::convertForExecutor).toList());
        combinedFiles.addAll(userFiles.stream().map(com.dumva.examsubeval.infrastructure.executor.helper.dto.FileEntry::convertForExecutor).toList());
        return combinedFiles;
    }
}
