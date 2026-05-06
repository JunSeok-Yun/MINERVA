package com.dumva.exam.core.problem.application.dto.codereview;

import com.dumva.exam.core.problem.application.ProblemCommonService;
import com.dumva.exam.core.problem.application.ProblemSaveStrategy;
import com.dumva.exam.core.problem.application.dto.ProblemRequest;
import com.dumva.exam.core.problem.domain.entity.codereview.CodeReviewAnswer;
import com.dumva.exam.core.problem.domain.entity.codereview.CodeReviewProblem;
import com.dumva.exam.core.problem.domain.repository.codereview.CodeReviewAnswerRepository;
import com.dumva.exam.core.problem.domain.repository.codereview.CodeReviewProblemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CodeReviewProblemSaveStrategy implements ProblemSaveStrategy {

    private final ProblemCommonService problemCommonService;
    private final CodeReviewProblemRepository codeReviewProblemRepository;
    private final CodeReviewAnswerRepository codeReviewAnswerRepository;

    @Override
    public Long saveProblem(ProblemRequest request, Long authorId, String authorName, String authorEmail) {

        CodeReviewProblemCreateCommand command = (CodeReviewProblemCreateCommand) request;

        Long problemId = problemCommonService.saveProblemBase(
                command.problemType(),
                command.title(),
                command.description(),
                authorId,
                authorName,
                authorEmail
        );

        CodeReviewProblem codeReviewProblem =
                CodeReviewProblem.builder()
                        .problemId(problemId)
                        .version(1)
                        .content(command.content())
                        .language(command.language())
                        .build();
        codeReviewProblemRepository.save(codeReviewProblem);

        for (CodeReviewAnswerCommand answer : command.answers()) {
            CodeReviewAnswer entity = CodeReviewAnswer.builder()
                    .problemId(problemId)
                    .version(1)
                    .answerNumber(answer.answerNumber())
                    .startLine(answer.startLine())
                    .endLine(answer.endLine())
                    .answer(answer.answer())
                    .build();
            codeReviewAnswerRepository.save(entity);
        }

        return problemId;
    }
}
