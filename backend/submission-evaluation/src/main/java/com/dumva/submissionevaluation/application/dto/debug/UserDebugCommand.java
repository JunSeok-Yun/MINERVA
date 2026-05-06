package com.dumva.submissionevaluation.application.dto.debug;

import com.dumva.submissionevaluation.application.dto.FileEntry;
import com.dumva.submissionevaluation.domain.entity.mongo.SubmittedFile;

import java.util.List;

public record UserDebugCommand(
        String entryPoint,
        String language,
        String input,
        List<FileEntry> files,
        String jobId
) {
    public List<SubmittedFile> toFileEntity() {
        return files.stream()
                .map(file -> SubmittedFile.of(file.path(), file.content()))
                .toList();
    }

    public UserDebugCommand withInput(String input) {
        return new UserDebugCommand(entryPoint, language, input, files, jobId);
    }
}
