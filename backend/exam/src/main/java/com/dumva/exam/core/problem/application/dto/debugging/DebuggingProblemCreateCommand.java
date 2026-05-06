package com.dumva.exam.core.problem.application.dto.debugging;

import com.dumva.exam.core.problem.application.FileStructure;
import com.dumva.exam.core.problem.application.dto.ProblemRequest;
import com.dumva.exam.global.constant.ProblemType;

import java.util.List;

public record DebuggingProblemCreateCommand(
        Integer problemNo,
        ProblemType problemType,
        String title,
        String description,
        String language,
        Integer timeoutMs,
        Integer memoryLimitMb,
        List<FileStructure> fileStructures,
        List<TestCaseCommand> testCases
) implements ProblemRequest {
}
