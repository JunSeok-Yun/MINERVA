package com.dumva.submissionevaluation.application.dto.debug;

import com.dumva.submissionevaluation.application.dto.FileEntry;

import java.util.List;

public record DebugValidateCommand(
        String entryPoint,
        String language,
        List<ExecutionData> data,
        List<FileEntry> files,
        String jobId
) {
    public record ExecutionData(
            String input,
            String output
    ) {}

    public UserDebugCommand withInput(String input) {
        return new UserDebugCommand(entryPoint, language, input, files, jobId);
    }
}
