package com.dumva.exam.core.problem.application.dto.assignment;

import com.dumva.exam.core.problem.application.ProblemCommonService;
import com.dumva.exam.core.problem.application.ProblemSaveStrategy;
import com.dumva.exam.core.problem.application.FileStructure;
import com.dumva.exam.core.problem.application.dto.ProblemRequest;
import com.dumva.exam.core.problem.domain.entity.assignment.AssignmentProblemCode;
import com.dumva.exam.core.problem.domain.repository.assignment.AssignmentProblemCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AssignmentProblemSaveStrategy implements ProblemSaveStrategy {
    private final AssignmentProblemCodeRepository assignmentCodeRepository;
    private final ProblemCommonService problemCommonService;

    @Override
    public Long saveProblem(ProblemRequest request, Long authorId, String authorName, String authorEmail) {

        AssignmentProblemCreateCommand command = (AssignmentProblemCreateCommand) request;

        Long problemId = problemCommonService.saveProblemBase(
                command.problemType(),
                command.title(),
                command.description(),
                authorId,
                authorName,
                authorEmail
        );

        for (FileStructure file : command.fileStructures()) {
            AssignmentProblemCode code =
                    AssignmentProblemCode.builder()
                            .problemId(problemId)
                            .version(1)
                            .projectType(problemCommonService.checkProjectType(file.filePath()))
                            .filePath(problemCommonService.exchangeFilePath(file.filePath()))
                            .content(file.content())
                            .language(command.language())
                            .build();
            assignmentCodeRepository.save(code);
        }
        return problemId;
    }

}

