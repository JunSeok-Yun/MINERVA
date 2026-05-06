package com.dumva.exam.core.problem.application.dto.debugging;

import com.dumva.exam.core.problem.application.ProblemCommonService;
import com.dumva.exam.core.problem.application.ProblemSaveStrategy;
import com.dumva.exam.core.problem.application.FileStructure;
import com.dumva.exam.core.problem.application.dto.ProblemRequest;
import com.dumva.exam.core.problem.domain.entity.debugging.DebuggingProblemCode;
import com.dumva.exam.core.problem.domain.entity.debugging.DebuggingTestCase;
import com.dumva.exam.core.problem.domain.repository.debugging.DebuggingProblemCodeRepository;
import com.dumva.exam.core.problem.domain.repository.debugging.DebuggingTestCaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DebuggingProblemSaveStrategy implements ProblemSaveStrategy {

    private final ProblemCommonService problemCommonService;
    private final DebuggingProblemCodeRepository debuggingCodeRepository;
    private final DebuggingTestCaseRepository testCaseRepository;

    @Override
    public Long saveProblem(ProblemRequest request, Long authorId, String authorName, String authorEmail) {

        DebuggingProblemCreateCommand command = (DebuggingProblemCreateCommand) request;

        Long problemId = problemCommonService.saveProblemBase(
                command.problemType(),
                command.title(),
                command.description(),
                authorId,
                authorName,
                authorEmail
        );

        for (FileStructure file : command.fileStructures()) {
            DebuggingProblemCode code = DebuggingProblemCode.builder()
                    .problemId(problemId)
                    .version(1)
                    .projectType(problemCommonService.checkProjectType(file.filePath()))
                    .filePath(problemCommonService.exchangeFilePath(file.filePath()))
                    .content(file.content())
                    .language(command.language())
                    .build();
            debuggingCodeRepository.save(code);
        }

        for (TestCaseCommand testCase : command.testCases()) {
            DebuggingTestCase entity = DebuggingTestCase.builder()
                    .problemId(problemId)
                    .version(1)
                    .testCaseNumber(testCase.testCaseNumber())
                    .inputData(testCase.inputData())
                    .outputData(testCase.outputData())
                    .isHidden(testCase.isHidden())
                    .timeoutMs(command.timeoutMs())
                    .memoryLimitMb(command.memoryLimitMb())
                    .build();
            testCaseRepository.save(entity);
        }

        return problemId;
    }

}
