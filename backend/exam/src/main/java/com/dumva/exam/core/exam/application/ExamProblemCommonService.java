package com.dumva.exam.core.exam.application;

import com.dumva.exam.core.exam.domain.entity.exam.Exam;
import com.dumva.exam.core.problem.application.FileStructureResponse;
import com.dumva.exam.core.problem.application.dto.assignment.AssignmentExamProblemResponse;
import com.dumva.exam.core.problem.application.dto.codereview.CodeReviewExamProblemResponse;
import com.dumva.exam.core.problem.application.dto.debugging.DebuggingExamProblemResponse;
import com.dumva.exam.core.problem.application.dto.debugging.TestCaseResponse;
import com.dumva.exam.core.problem.application.dto.intent.HighlightResponse;
import com.dumva.exam.core.problem.application.dto.intent.IntentExamProblemResponse;
import com.dumva.exam.core.problem.domain.entity.Problem;
import com.dumva.exam.core.problem.domain.entity.assignment.AssignmentProblemCode;
import com.dumva.exam.core.problem.domain.entity.codereview.CodeReviewProblem;
import com.dumva.exam.core.problem.domain.entity.debugging.DebuggingProblemCode;
import com.dumva.exam.core.problem.domain.entity.debugging.DebuggingTestCase;
import com.dumva.exam.core.exam.domain.entity.exam.ExamProblem;
import com.dumva.exam.core.problem.domain.entity.intetnt.IntentProblemCode;
import com.dumva.exam.core.problem.domain.entity.intetnt.IntentQuestionAnswer;
import com.dumva.exam.core.problem.domain.repository.assignment.AssignmentProblemCodeRepository;
import com.dumva.exam.core.problem.domain.repository.codereview.CodeReviewProblemRepository;
import com.dumva.exam.core.problem.domain.repository.debugging.DebuggingProblemCodeRepository;
import com.dumva.exam.core.problem.domain.repository.debugging.DebuggingTestCaseRepository;
import com.dumva.exam.core.problem.domain.repository.intent.IntentProblemCodeRepository;
import com.dumva.exam.core.problem.domain.repository.intent.IntentQuestionAnswerRepository;
import com.dumva.exam.global.constant.ProblemType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamProblemCommonService {

    private final CodeReviewProblemRepository codeReviewProblemRepository;
    private final IntentProblemCodeRepository intentProblemCodeRepository;
    private final IntentQuestionAnswerRepository intentQuestionAnswerRepository;
    private final AssignmentProblemCodeRepository assignmentProblemCodeRepository;
    private final DebuggingProblemCodeRepository debuggingProblemCodeRepository;
    private final DebuggingTestCaseRepository debuggingTestCaseRepository;

    public AssignmentExamProblemResponse getAssignmentProblem(ExamProblem examProblem, Problem problem) {

        List<AssignmentProblemCode> problemCodes = assignmentProblemCodeRepository
                .findByProblemIdAndVersion(problem.getProblemId(), problem.getVersion());

        if (problemCodes.isEmpty()) {
            throw new IllegalStateException("Assignment 문제의 파일 구조를 찾을 수 없습니다. problemId: " + problem.getProblemId());
        }

        List<FileStructureResponse> fileStructures = problemCodes.stream()
                .map(code -> FileStructureResponse.of(code.getFilePath(), code.getContent()))
                .collect(Collectors.toList());

        String language = problemCodes.getFirst().getLanguage();

        return AssignmentExamProblemResponse.of(
                problem.getProblemId(),
                examProblem.getProblemNo(),
                problem.getTitle(),
                ProblemType.ASSIGNMENT,
                language,
                problem.getDescription(),
                fileStructures
        );
    }

    /**
     * CODE_REVIEW 문제 조회
     */
    public CodeReviewExamProblemResponse getCodeReviewProblem(ExamProblem examProblem,
                                                               Problem problem) {

        CodeReviewProblem codeReviewProblem = codeReviewProblemRepository
                .findByProblemIdAndVersion(problem.getProblemId(),
                        problem.getVersion())
                .orElseThrow(() -> new IllegalStateException(
                        "CodeReview 문제를 찾을 수 없습니다. problemId: " +
                                problem.getProblemId()));

        return CodeReviewExamProblemResponse.of(
                problem.getProblemId(),
                examProblem.getProblemNo(),
                problem.getTitle(),
                codeReviewProblem.getLanguage(),
                problem.getDescription(),
                codeReviewProblem.getContent()
        );
    }

    /**
     * DEBUGGING 문제 조회
     */
    public DebuggingExamProblemResponse getDebuggingProblem(ExamProblem examProblem,
                                                             Problem problem) {

        // 파일 구조 조회
        List<DebuggingProblemCode> problemCodes = debuggingProblemCodeRepository
                .findByProblemIdAndVersion(problem.getProblemId(),
                        problem.getVersion());

        if (problemCodes.isEmpty()) {
            throw new IllegalStateException(
                    "Debugging 문제의 파일 구조를 찾을 수 없습니다. problemId: " +
                            problem.getProblemId());
        }

        List<FileStructureResponse> fileStructures = problemCodes.stream()
                .map(code -> FileStructureResponse.of(code.getFilePath(),
                        code.getContent()))
                .collect(Collectors.toList());

        String language = problemCodes.get(0).getLanguage();

        // 테스트 케이스 조회 (숨겨지지 않은 것만)
        List<DebuggingTestCase> testCases = debuggingTestCaseRepository
                .findByProblemIdAndVersionAndIsHiddenFalse(problem.getProblemId(),
                        problem.getVersion());

        if (testCases.isEmpty()) {
            throw new IllegalStateException(
                    "Debugging 문제의 테스트 케이스를 찾을 수 없습니다. problemId: "
                            + problem.getProblemId());
        }

        List<TestCaseResponse> testCaseResponses = testCases.stream()
                .map(tc -> TestCaseResponse.of(
                        tc.getTestCaseNumber(),
                        tc.getInputData(),
                        tc.getOutputData()
                ))
                .collect(Collectors.toList());

        // 첫 번째 테스트 케이스의 제한사항 사용
        DebuggingTestCase firstTestCase = testCases.get(0);

        return DebuggingExamProblemResponse.of(
                problem.getProblemId(),
                examProblem.getProblemNo(),
                problem.getTitle(),
                language,
                problem.getCreatedAt(),
                problem.getDescription(),
                fileStructures,
                firstTestCase.getTimeoutMs(),
                firstTestCase.getMemoryLimitMb(),
                testCaseResponses
        );
    }

    /**
     * INTENT 문제 조회
     */
    public IntentExamProblemResponse getIntentProblem(ExamProblem examProblem, Problem
            problem) {

        // 코드 내용 조회
        IntentProblemCode intentProblemCode = intentProblemCodeRepository
                .findByProblemIdAndVersion(problem.getProblemId(),
                        problem.getVersion())
                .orElseThrow(() -> new IllegalStateException(
                        "Intent 문제 코드를 찾을 수 없습니다. problemId: " +
                                problem.getProblemId()));

        // 하이라이트(질문) 조회
        List<IntentQuestionAnswer> questionAnswers = intentQuestionAnswerRepository
                .findByProblemIdAndVersionOrderByQuestionNumber(
                        problem.getProblemId(), problem.getVersion());

        List<HighlightResponse> highlights = questionAnswers.stream()
                .map(qa -> HighlightResponse.of(
                        qa.getQuestionNumber(),
                        qa.getStartLine(),
                        qa.getEndLine(),
                        qa.getQuestion()
                ))
                .collect(Collectors.toList());

        return IntentExamProblemResponse.of(
                problem.getProblemId(),
                examProblem.getProblemNo(),
                problem.getTitle(),
                intentProblemCode.getLanguage(),
                problem.getDescription(),
                intentProblemCode.getContent(),
                highlights
        );
    }

    /**
     * 시험 수정 가능 여부 검증
     */
    public void validateExamEditable(Exam exam, Long requestUserId) {

        // 1. 작성자 확인
        if (!exam.getAuthorUserId().equals(requestUserId)) {
            throw new IllegalStateException("시험 작성자만 수정할 수 있습니다.");
        }

        // 2. 임시저장 상태 확인
        if (exam.getIsDraft()) {
            throw new IllegalStateException("임시저장 상태의 시험은 이 API로 수정할 수 없습니다. Draft API를 사용하세요.");
        }

        // 3. 확정 여부 확인
        if (exam.getIsConfirmed()) {
            throw new IllegalStateException("확정된 시험은 수정할 수 없습니다.");
        }
    }

}
