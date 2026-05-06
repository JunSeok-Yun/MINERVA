package com.dumva.exam.core.exam.application;

import com.dumva.exam.core.exam.application.dto.exam.ExamWithProblemsResponse;
import com.dumva.exam.core.exam.domain.entity.exam.Exam;
import com.dumva.exam.core.exam.domain.repository.exam.ExamRepository;
import com.dumva.exam.core.problem.application.dto.ProblemResponse;
import com.dumva.exam.core.problem.domain.entity.Problem;
import com.dumva.exam.core.problem.domain.entity.ProblemBase;
import com.dumva.exam.core.exam.domain.entity.exam.ExamProblem;
import com.dumva.exam.core.problem.domain.repository.ProblemBaseRepository;
import com.dumva.exam.core.problem.domain.repository.ProblemRepository;
import com.dumva.exam.core.exam.domain.repository.exam.ExamProblemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExamProblemQueryService {

    private final ExamRepository examRepository;
    private final ExamProblemRepository examProblemRepository;
    private final ProblemRepository problemRepository;
    private final ProblemBaseRepository problemBaseRepository;
    private final ExamProblemCommonService examProblemCommonService;

    /**
     * 시험의 모든 문제 조회
     */
    public ExamWithProblemsResponse getAllProblems(Long examId) {

        // 1. Exam 정보 조회
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new IllegalArgumentException("시험을 찾을 수 없습니다. examId: " + examId));

        // 2. 해당 시험의 모든 ExamProblem 조회 (problemNo순서대로)
        List<ExamProblem> examProblems = examProblemRepository
                .findByExamIdOrderByProblemNoAsc(examId);

        // 3. 각 문제별로 상세 정보 조회
        List<ProblemResponse> problemResponses = new ArrayList<>();

        for (ExamProblem examProblem : examProblems) {
            try {
                ProblemResponse problemResponse = getProblemResponse(examProblem);
                problemResponses.add(problemResponse);
            } catch (Exception e) {
                // 특정 문제 조회 실패 시 로깅하고 계속 진행
                // 또는 예외를 던져서 전체 조회 실패 처리 가능
                throw new IllegalStateException("문제 조회 실패. problemId: " + examProblem.getProblemId(), e);
            }
        }

        return ExamWithProblemsResponse.of(
                exam.getId(),
                exam.getExamTitle(),
                exam.getStartTime(),
                exam.getEndTime(),
                exam.getAuthorUserName(),
                exam.getAuthorUserEmail(),
                problemResponses
        );
    }

    /**
     * ExamProblem로부터 ProblemResponse 생성
     */
    private ProblemResponse getProblemResponse(ExamProblem examProblem) {

        // 1. Problem 기본 정보 조회
        Problem problem = problemRepository
                .findByProblemIdAndIsCurrentVersion(examProblem.getProblemId(), true)
                .orElseThrow(() -> new IllegalArgumentException("문제를 찾을 수 없습니다. problemId: " + examProblem.getProblemId()));

        // 2. ProblemBase에서 문제 타입 확인
        ProblemBase problemBase = problemBaseRepository
                .findById(examProblem.getProblemId())
                .orElseThrow(() -> new IllegalArgumentException("문제 기본 정보를 찾을 수 없습니다. problemId: " + examProblem.getProblemId()));

        // 3. 문제 타입에 따라 분기 처리
        return switch (problemBase.getProblemType()) {
            case ASSIGNMENT -> examProblemCommonService.getAssignmentProblem(examProblem, problem);
            case CODE_REVIEW -> examProblemCommonService.getCodeReviewProblem(examProblem, problem);
            case DEBUGGING -> examProblemCommonService.getDebuggingProblem(examProblem, problem);
            case INTENT -> examProblemCommonService.getIntentProblem(examProblem, problem);
        };
    }



    /**
     * 단일 문제 조회 (모든 타입 통합)
     */
    public ProblemResponse getProblem(Long examId, Long problemId) {

        // 1. ExamProblem 존재 확인
        ExamProblem examProblem = examProblemRepository
                .findByExamIdAndProblemId(examId, problemId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "해당 시험에 문제가 존재하지 않습니다. examId: " + examId +
                                ", problemId: " + problemId));

        // 2. Problem 기본 정보 조회
        Problem problem = problemRepository
                .findByProblemIdAndIsCurrentVersion(problemId, true)
                .orElseThrow(() -> new IllegalArgumentException(
                        "문제를 찾을 수 없습니다. problemId: " + problemId));

        // 3. ProblemBase에서 문제 타입 확인
        ProblemBase problemBase = problemBaseRepository
                .findById(problemId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "문제 기본 정보를 찾을 수 없습니다. problemId: " +
                                problemId));

        // 4. 문제 타입에 따라 분기 처리
        return switch (problemBase.getProblemType()) {
            case ASSIGNMENT -> examProblemCommonService.getAssignmentProblem(examProblem, problem);
            case CODE_REVIEW -> examProblemCommonService.getCodeReviewProblem(examProblem, problem);
            case DEBUGGING -> examProblemCommonService.getDebuggingProblem(examProblem, problem);
            case INTENT -> examProblemCommonService.getIntentProblem(examProblem, problem);
        };
    }
}
