package com.dumva.submissionevaluation.presentation.dto.debug;

import com.dumva.submissionevaluation.application.dto.debug.UserDebugCommand;

import java.util.List;

public record DebugRequest(
        String entryPoint,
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

    public UserDebugCommand toCommand(String jobId) {
        return new UserDebugCommand(
                entryPoint,
                language,
                null,
                files.stream()
                        .map(DebugRequest.FileEntry::toCommandEntry)
                        .toList(),
                jobId
        );
    }
}
