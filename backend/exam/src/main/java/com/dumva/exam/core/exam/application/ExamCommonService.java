package com.dumva.exam.core.exam.application;

import com.dumva.exam.core.problem.domain.entity.Problem;
import com.dumva.exam.core.problem.domain.entity.assignment.AssignmentProblemCode;
import com.dumva.exam.core.problem.domain.entity.codereview.CodeReviewAnswer;
import com.dumva.exam.core.problem.domain.entity.codereview.CodeReviewProblem;
import com.dumva.exam.core.problem.domain.entity.debugging.DebuggingProblemCode;
import com.dumva.exam.core.problem.domain.entity.intetnt.IntentProblemCode;
import com.dumva.exam.core.problem.domain.entity.intetnt.IntentQuestionAnswer;
import com.dumva.exam.core.problem.domain.repository.assignment.AssignmentProblemCodeRepository;
import com.dumva.exam.core.problem.domain.repository.codereview.CodeReviewAnswerRepository;
import com.dumva.exam.core.problem.domain.repository.codereview.CodeReviewProblemRepository;
import com.dumva.exam.core.problem.domain.repository.debugging.DebuggingProblemCodeRepository;
import com.dumva.exam.core.problem.domain.repository.intent.IntentProblemCodeRepository;
import com.dumva.exam.core.problem.domain.repository.intent.IntentQuestionAnswerRepository;
import com.dumva.exam.core.exam.infrastructure.grading.dto.ExamFileStructure;
import com.dumva.exam.core.exam.infrastructure.grading.dto.ExamIntentCommentSolution;
import com.dumva.exam.core.exam.infrastructure.grading.dto.ExamProblemRequest;
import com.dumva.exam.core.exam.infrastructure.grading.dto.ExamReviewSolution;
import com.dumva.exam.global.constant.ProblemType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamCommonService {

    private final CodeReviewProblemRepository codeReviewProblemRepository;
    private final CodeReviewAnswerRepository codeReviewAnswerRepository;
    private final IntentProblemCodeRepository intentProblemCodeRepository;
    private final IntentQuestionAnswerRepository intentQuestionAnswerRepository;
    private final AssignmentProblemCodeRepository assignmentProblemCodeRepository;
    private final DebuggingProblemCodeRepository debuggingProblemCodeRepository;

    /**
     * CODE_REVIEW 문제 변환
     */
    public ExamProblemRequest convertCodeReviewProblem(Long problemId, Problem problem) {
        // 최신 버전의 코드리뷰 문제 조회
        CodeReviewProblem codeReviewProblem = codeReviewProblemRepository
                .findByProblemIdAndVersion(problemId, problem.getVersion())
                .orElseThrow(() -> new IllegalArgumentException("CodeReviewProblem not found: " + problemId));

        // 정답 조회
        List<CodeReviewAnswer> answers = codeReviewAnswerRepository.findByProblemIdAndVersionOrderByAnswerNumber(problemId, problem.getVersion());

        // ExamReviewSolution으로 변환
        List<ExamReviewSolution> reviews = answers.stream()
                .map(answer -> new ExamReviewSolution(
                        answer.getAnswerNumber(),
                        answer.getStartLine(),
                        answer.getEndLine(),
                        answer.getAnswer()
                ))
                .collect(Collectors.toList());

        return new ExamProblemRequest(
                problemId,
                problem.getTitle(),
                ProblemType.CODE_REVIEW.toGradingType(),
                answers.size(),  // totalQuestionCount
                codeReviewProblem.getContent(),  // problemCode
                codeReviewProblem.getLanguage(),
                reviews,
                null,  // solutionIntentComments
                null,  // solutionEntryPoint
                null   // solutionFiles
        );
    }

    /**
     * INTENT 문제 변환
     */
    public ExamProblemRequest convertIntentProblem(Long problemId, Problem problem) {
        // 최신 버전의 의도파악 문제 조회
        IntentProblemCode intentProblemCode = intentProblemCodeRepository
                .findByProblemIdAndVersion(problemId, problem.getVersion())
                .orElseThrow(() -> new IllegalArgumentException("IntentProblemCode not found: " +
                        problemId));

        // 정답 조회
        List<IntentQuestionAnswer> questionAnswers = intentQuestionAnswerRepository
                .findByProblemIdAndVersionOrderByQuestionNumber(problemId, problem.getVersion());

        // ExamIntentCommentSolution으로 변환
        List<ExamIntentCommentSolution> intentComments = questionAnswers.stream()
                .map(qa -> new ExamIntentCommentSolution(
                        qa.getQuestionNumber(),
                        qa.getStartLine(),
                        qa.getEndLine(),
                        qa.getAnswer()  // comment에 answer 사용
                ))
                .collect(Collectors.toList());

        return new ExamProblemRequest(
                problemId,
                problem.getTitle(),
                ProblemType.INTENT.toGradingType(),
                questionAnswers.size(),  // totalQuestionCount
                intentProblemCode.getContent(),  // problemCode
                intentProblemCode.getLanguage(),
                null,  // solutionReviews
                intentComments,
                null,  // solutionEntryPoint
                null   // solutionFiles
        );
    }

    /**
     * ASSIGNMENT 문제 변환
     */
    public ExamProblemRequest convertAssignmentProblem(Long problemId, Problem problem) {
        // 최신 버전의 과제 문제 코드들 조회
        List<AssignmentProblemCode> problemCodes = assignmentProblemCodeRepository
                .findByProblemIdAndVersion(problemId, problem.getVersion());

        // ExamFileStructure로 변환
        List<ExamFileStructure> files = problemCodes.stream()
                .map(code -> new ExamFileStructure(
                        code.getFilePath(),
                        code.getContent()
                ))
                .collect(Collectors.toList());

        // entryPoint 찾기 (예: main.py, Main.java 등)
        String entryPoint = problemCodes.stream()
                .filter(code -> isEntryPoint(code.getFilePath()))
                .map(AssignmentProblemCode::getFilePath)
                .findFirst()
                .orElse(problemCodes.isEmpty() ? null : problemCodes.get(0).getFilePath());

        // language 찾기 (첫 번째 파일의 language 사용)
        String language = problemCodes.isEmpty() ? null : problemCodes.get(0).getLanguage();

        return new ExamProblemRequest(
                problemId,
                problem.getTitle(),
                ProblemType.ASSIGNMENT.toGradingType(),
                null,  // totalQuestionCount
                null,  // problemCode
                language,
                null,  // solutionReviews
                null,  // solutionIntentComments
                entryPoint,
                files
        );
    }

    /**
     * DEBUGGING 문제 변환
     */
    public ExamProblemRequest convertDebuggingProblem(Long problemId, Problem problem) {
        // 최신 버전의 디버깅 문제 코드들 조회
        List<DebuggingProblemCode> problemCodes = debuggingProblemCodeRepository
                .findByProblemIdAndVersion(problemId, problem.getVersion());

        // ExamFileStructure로 변환
        List<ExamFileStructure> files = problemCodes.stream()
                .map(code -> new ExamFileStructure(
                        code.getFilePath(),
                        code.getContent()
                ))
                .collect(Collectors.toList());

        // entryPoint 찾기
        String entryPoint = problemCodes.stream()
                .filter(code -> isEntryPoint(code.getFilePath()))
                .map(DebuggingProblemCode::getFilePath)
                .findFirst()
                .orElse(problemCodes.isEmpty() ? null : problemCodes.getFirst().getFilePath());

        // language 찾기
        String language = problemCodes.isEmpty() ? null : problemCodes.getFirst().getLanguage();

        return new ExamProblemRequest(
                problemId,
                problem.getTitle(),
                ProblemType.DEBUGGING.toGradingType(),
                null,  // totalQuestionCount
                null,  // problemCode
                language,
                null,  // solutionReviews
                null,  // solutionIntentComments
                entryPoint,
                files
        );
    }

    /**
     * 파일 경로가 entryPoint인지 판별하는 헬퍼 메서드
     */
    private boolean isEntryPoint(String filePath) {
        String lowerPath = filePath.toLowerCase();
        return lowerPath.contains("main.") ||
                lowerPath.endsWith("main.java");
    }
}
