package com.dumva.submissionevaluation.presentation.dto.assignment;

import com.dumva.submissionevaluation.application.dto.assignment.UserAssignmentCommand;

import java.util.List;

public record AssignmentRequest(
        String language,
        List<FileEntry> files
) {
    public record  FileEntry(
            String path,
            String content
    ) {
        public com.dumva.submissionevaluation.application.dto.FileEntry toCommandEntry() {
            return new com.dumva.submissionevaluation.application.dto.FileEntry(path, content);
        }

    }

    public UserAssignmentCommand toCommand() {
        return new UserAssignmentCommand(
                "spring",
                files.stream()
                        .map(FileEntry::toCommandEntry)
                        .toList()
        );
    }
}
