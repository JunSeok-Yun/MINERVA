package com.dumva.exam.core.exam.presentation;

import com.dumva.common.context.UserContextHolder;
import com.dumva.common.response.ApiResponse;
import com.dumva.common.response.ResponseCode;
import com.dumva.exam.core.exam.application.ExamProblemQueryService;
import com.dumva.exam.core.exam.application.ExamService;
import com.dumva.exam.core.exam.application.dto.exam.ExamUpdateCommand;
import com.dumva.exam.core.exam.application.dto.exam.ExamWithProblemsResponse;
import com.dumva.exam.core.problem.application.dto.ProblemResponse;
import com.dumva.exam.core.exam.application.dto.exam.ExamListResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/exams")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;
    private final ExamProblemQueryService examProblemQueryService;

    /**
     * 임시저장을 정식 등록으로 전환
     */
    @PostMapping("/publish")
    public ApiResponse<Long> publishExam() {
        Long userId = UserContextHolder.getUserId();
        String userName = UserContextHolder.getNickname();
        String userEmail = UserContextHolder.getNickname();

        Long examId = examService.publishDraftToExam(userId, userName, userEmail);

        return ApiResponse.ok(examId);
    }

    /**
     * 진행 중인 시험 목록 조회
     */
    @GetMapping("/active")
    public ApiResponse<ExamListResponse> getActiveExams() {

        ExamListResponse response = examService.getActiveExams();

        return ApiResponse.ok(response);
    }


    /**
     * 준비 중인 시험 목록 조회
     */
    @GetMapping("/prepared")
    public ApiResponse<ExamListResponse> getPreparedExam() {

        ExamListResponse response = examService.getPreparedExams();

        return ApiResponse.ok(response);
    }

    /**
     * 시험 확정
     */
    @PatchMapping("/{examId}/confirm")
    public ApiResponse<Void> confirmExam(@PathVariable Long examId) {

        Long userId = UserContextHolder.getUserId();
        examService.confirmExam(examId, userId);

        return ApiResponse.of(ResponseCode.OK);
    }

    /**
     * 시험의 모든 문제 조회 (NEW)
     */
    @GetMapping("/{examId}")
    public ApiResponse<ExamWithProblemsResponse> getAllProblems(@PathVariable Long examId) {

        ExamWithProblemsResponse response = examProblemQueryService.getAllProblems(examId);

        return ApiResponse.ok(response);
    }


    /**
     * 단일 문제 조회 (모든 타입 통합)
     * - ASSIGNMENT, CODE_REVIEW, DEBUGGING, INTENT 모두 처리
     */
    @GetMapping("/{examId}/problems/{problemId}")
    public ApiResponse<ProblemResponse> getProblem(
            @PathVariable Long examId,
            @PathVariable Long problemId
    ) {
        ProblemResponse response = examProblemQueryService.getProblem(examId, problemId);

        return ApiResponse.ok(response);
    }

    /**
     * 시험 수정 (확정 전까지만 가능)
     */
    @PutMapping("/{examId}")
    public ApiResponse<Void> updateExam(
            @PathVariable Long examId,
            @RequestBody ExamUpdateCommand command
    ) {
        Long userId = UserContextHolder.getUserId();

        examService.updateExam(examId, command, userId);

        return ApiResponse.of(ResponseCode.OK);
    }

}
