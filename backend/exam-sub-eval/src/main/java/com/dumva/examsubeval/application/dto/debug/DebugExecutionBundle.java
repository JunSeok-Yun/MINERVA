package com.dumva.examsubeval.application.dto.debug;

import com.dumva.examsubeval.application.dto.FileEntry;
import com.dumva.examsubeval.application.dto.submission.SubmitDebugCommand;

import java.util.List;

public record DebugExecutionBundle(
        String entryPoint,
        String language,
        String input,
        String output,
        List<FileEntry> files,
        String jobId
) {


    public static DebugExecutionBundle from(SubmitDebugCommand submitted, String input, String output) {
        return new DebugExecutionBundle(
                submitted.getEntryPoint(),
                submitted.getLanguage(),
                input,
                output,
                submitted.getFiles(),
                submitted.getJobId()
        );
    }
}
