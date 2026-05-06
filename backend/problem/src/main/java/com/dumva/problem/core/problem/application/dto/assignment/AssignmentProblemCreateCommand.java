package com.dumva.problem.core.problem.application.dto.assignment;

import com.dumva.problem.core.problem.application.dto.FileStructure;
import com.dumva.problem.core.problem.application.dto.ProblemBaseInfo;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record AssignmentProblemCreateCommand(
        ProblemBaseInfo baseInfo,
        String language,
        List<FileStructure> fileStructures
) {
    @JsonCreator
    public static AssignmentProblemCreateCommand of(
            @JsonProperty("baseInfo") ProblemBaseInfo baseInfo,
            @JsonProperty("language") String language,
            @JsonProperty("fileStructures") List<FileStructure> fileStructures
    ) {
        // 검증 로직을 여기서 수행
        if (fileStructures == null ||
                fileStructures.isEmpty()) {
            throw new IllegalArgumentException("파일구조가 필요합니다.");
        }

        // 검증 통과 후 record 생성
        return new AssignmentProblemCreateCommand(baseInfo,
                language, fileStructures);
    }
}
