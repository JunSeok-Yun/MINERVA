package com.dumva.submissionevaluation.application.dto.assignment;

import com.dumva.submissionevaluation.application.dto.FileEntry;
import com.dumva.submissionevaluation.domain.entity.mongo.SubmittedFile;

import java.util.List;

public record UserAssignmentCommand(
        String language,
        List<FileEntry> files
) {

    public static UserAssignmentCommand of(String language, List<FileEntry> files) {
        return new UserAssignmentCommand(language, files);
    }

    public List<SubmittedFile> toFileEntity() {
        return files.stream()
                .map(file -> SubmittedFile.of(file.path(), file.content()))
                .toList();
    }
}
