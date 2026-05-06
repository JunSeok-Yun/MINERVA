package com.dumva.submissionevaluation.presentation.dto.debug;

import com.dumva.submissionevaluation.application.dto.debug.DebugValidateCommand;

import java.util.List;

public record DebugValidateRequest(
        String entryPoint,
        String language,
        List<FileEntry> files,
        List<ExecutionData> data
) {
    public record ExecutionData(
            String input,
            String output
    ) {}

    public record FileEntry(
            String path,
            String content
    ) {
        public com.dumva.submissionevaluation.application.dto.FileEntry toCommandEntry() {
            return new com.dumva.submissionevaluation.application.dto.FileEntry(path, content);
        }
    }

    public DebugValidateCommand toCommand(String jobId) {
        List<com.dumva.submissionevaluation.application.dto.FileEntry> mappedFiles =
                files.stream()
                        .map(FileEntry::toCommandEntry)
                        .toList();
        List<DebugValidateCommand.ExecutionData> mappedData =
                data.stream()
                        .map(d -> new DebugValidateCommand.ExecutionData(
                                d.input(),
                                d.output()
                        ))
                        .toList();
        return new DebugValidateCommand(
                entryPoint,
                language,
                mappedData,
                mappedFiles,
                jobId
        );
    }
}