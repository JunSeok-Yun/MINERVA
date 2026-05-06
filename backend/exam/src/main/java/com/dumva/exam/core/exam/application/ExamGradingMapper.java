package com.dumva.exam.core.exam.application;

import com.dumva.exam.core.problem.domain.entity.Problem;
import com.dumva.exam.core.problem.domain.entity.ProblemBase;
import com.dumva.exam.core.exam.domain.entity.exam.Exam;
import com.dumva.exam.core.exam.domain.entity.exam.ExamProblem;
import com.dumva.exam.core.problem.domain.repository.ProblemBaseRepository;
import com.dumva.exam.core.problem.domain.repository.ProblemRepository;
import com.dumva.exam.core.exam.domain.repository.exam.ExamProblemRepository;
import com.dumva.exam.core.exam.infrastructure.grading.dto.*;
import com.dumva.exam.global.constant.ProblemType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ExamGradingMapper {

    private final ExamProblemRepository examProblemRepository;
    private final ExamCommonService examCommonService;
    private final ProblemBaseRepository problemBaseRepository;
    private final ProblemRepository problemRepository;

    /**
     * Exam 엔티티를 GradingInitializationRequest로 변환
     */
    public GradingInitializationRequest toGradingRequest(Exam exam) {
        // 1. 시험에 속한 문제들 조회
        List<ExamProblem> examProblems = examProblemRepository.findByExamId(exam.getId());

        // 2. 각 문제를 ExamProblemRequest로 변환
        List<ExamProblemRequest> problemRequests = examProblems.stream()
                .map(this::toExamProblemRequest)
                .collect(Collectors.toList());

        // 3. 요청 DTO 생성
        return new GradingInitializationRequest(
                exam.getExamTitle(),
                exam.getId(),
                exam.getAuthorUserId(),
                exam.getStartTime(),
                exam.getEndTime(),
                problemRequests
        );
    }

    /**
     * ExamProblem을 ExamProblemRequest로 변환 (문제 타입별 분기)
     */
    private ExamProblemRequest toExamProblemRequest(ExamProblem examProblem) {
        Long problemId = examProblem.getProblemId();

        // 1. ProblemBase에서 문제 타입 조회
        ProblemBase problemBase = problemBaseRepository.findByProblemId(problemId)
                .orElseThrow(() -> new IllegalArgumentException("ProblemBase not found: " +
                        problemId));

        // 2. Problem에서 title, description 조회 (최신 버전)
        Problem problem = problemRepository.findByProblemIdAndIsCurrentVersion(problemId, true)
                .orElseThrow(() -> new IllegalArgumentException("Problem not found: " + problemId));

        // 3. 문제 타입별로 변환
        ProblemType problemType = problemBase.getProblemType();
        return switch (problemType) {
            case CODE_REVIEW -> examCommonService.convertCodeReviewProblem(problemId, problem);
            case INTENT -> examCommonService.convertIntentProblem(problemId, problem);
            case ASSIGNMENT -> examCommonService.convertAssignmentProblem(problemId, problem);
            case DEBUGGING -> examCommonService.convertDebuggingProblem(problemId, problem);
        };
    }
}
