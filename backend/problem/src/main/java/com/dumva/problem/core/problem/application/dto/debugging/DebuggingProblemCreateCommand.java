package com.dumva.problem.core.problem.application.dto.debugging;

import com.dumva.problem.core.problem.application.dto.FileStructure;
import com.dumva.problem.core.problem.application.dto.ProblemBaseInfo;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record DebuggingProblemCreateCommand(
        ProblemBaseInfo baseInfo,
        String language,
        List<FileStructure> fileStructures,
        Integer timeoutMs,
        Integer memoryLimitMb,
        List<TestCaseCommand> testCases
) {
    @JsonCreator
    public static DebuggingProblemCreateCommand of(
            @JsonProperty("baseInfo") ProblemBaseInfo baseInfo,
            @JsonProperty("language") String language,
            @JsonProperty("fileStructures") List<FileStructure> fileStructures,
            @JsonProperty("timeoutMs") Integer timeoutMs,
            @JsonProperty("memoryLimitMb") Integer memoryLimitMb,
            @JsonProperty("testCases") List<TestCaseCommand> testCases
    ) {
        // 검증 로직
        if (fileStructures == null ||
                fileStructures.isEmpty()) {
            throw new IllegalArgumentException("파일구조가 필요합니다.");
        }

        if (testCases == null || testCases.isEmpty()) {
            throw new IllegalArgumentException("테스트 케이스가 필요합니다.");
        }

        // timeoutMs와 memoryLimitMb 기본값 설정
        Integer finalTimeoutMs = (timeoutMs == null || timeoutMs == 0) ? 2000 : timeoutMs;
        Integer finalMemoryLimitMb = (memoryLimitMb == null || memoryLimitMb == 0) ? 256 : memoryLimitMb;

        return new DebuggingProblemCreateCommand(
                baseInfo,
                language,
                fileStructures,
                finalTimeoutMs,
                finalMemoryLimitMb,
                testCases
        );
    }
}

