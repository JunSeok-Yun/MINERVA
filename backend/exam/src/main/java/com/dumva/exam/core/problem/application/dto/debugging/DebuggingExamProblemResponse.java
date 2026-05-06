package com.dumva.exam.core.problem.application.dto.debugging;

import com.dumva.exam.core.problem.application.FileStructureResponse;
import com.dumva.exam.core.problem.application.dto.ProblemResponse;
import com.dumva.exam.global.constant.ProblemType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.List;

public record DebuggingExamProblemResponse(
        Long problemId,
        Integer problemNo,
        String title,
        ProblemType problemType,
        String language,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime createdAt,
        String description,
        List<FileStructureResponse> fileStructures,
        Integer timeoutMs,
        Integer memoryLimitMb,
        List<TestCaseResponse> testCases
)implements ProblemResponse {
    public static DebuggingExamProblemResponse of(
            Long problemId,
            Integer problemNo,
            String title,
            String language,
            LocalDateTime createdAt,
            String description,
            List<FileStructureResponse> fileStructures,
            Integer timeoutMs,
            Integer memoryLimitMb,
            List<TestCaseResponse> testCases
    ) {
        return new DebuggingExamProblemResponse(
                problemId,
                problemNo,
                title,
                ProblemType.DEBUGGING,
                language,
                createdAt,
                description,
                fileStructures,
                timeoutMs,
                memoryLimitMb,
                testCases
        );
    }

}
