package com.dumva.exam.core.problem.application.dto.intent;

import com.dumva.exam.core.problem.application.ProblemCommonService;
import com.dumva.exam.core.problem.application.ProblemSaveStrategy;
import com.dumva.exam.core.problem.application.dto.ProblemRequest;
import com.dumva.exam.core.problem.domain.entity.intetnt.IntentProblemCode;
import com.dumva.exam.core.problem.domain.entity.intetnt.IntentQuestionAnswer;
import com.dumva.exam.core.problem.domain.repository.intent.IntentProblemCodeRepository;
import com.dumva.exam.core.problem.domain.repository.intent.IntentQuestionAnswerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class IntentProblemSaveStrategy implements ProblemSaveStrategy {

    private final ProblemCommonService problemCommonService;
    private final IntentProblemCodeRepository intentProblemCodeRepository;
    private final IntentQuestionAnswerRepository intentQuestionAnswerRepository;

    @Override
    public Long saveProblem(ProblemRequest request, Long authorId, String authorName, String authorEmail) {

        IntentProblemCreateCommand command = (IntentProblemCreateCommand) request;

        Long problemId = problemCommonService.saveProblemBase(
                command.problemType(),
                command.title(),
                command.description(),
                authorId,
                authorName,
                authorEmail
        );

        IntentProblemCode intentProblemCode = IntentProblemCode.builder()
                        .problemId(problemId)
                        .version(1)
                        .content(command.content())
                        .language(command.language())
                        .build();
        intentProblemCodeRepository.save(intentProblemCode);

        for (IntentQuestionAnswerCommand qa : command.answers()) {
            IntentQuestionAnswer entity = IntentQuestionAnswer.builder()
                            .problemId(problemId)
                            .version(1)
                            .questionNumber(qa.questionNumber())
                            .question(qa.question())
                            .answer(qa.answer())
                            .startLine(qa.startLine())
                            .endLine(qa.endLine())
                            .build();
            intentQuestionAnswerRepository.save(entity);
        }

        return problemId;
    }

}
