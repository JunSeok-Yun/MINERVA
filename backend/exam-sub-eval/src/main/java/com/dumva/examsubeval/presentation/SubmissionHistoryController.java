package com.dumva.examsubeval.presentation;

import com.dumva.common.context.UserContextHolder;
import com.dumva.common.response.ApiResponse;
import com.dumva.examsubeval.application.SubmissionHistoryService;
import com.dumva.examsubeval.presentation.dto.history.AssignmentDetailResponse;
import com.dumva.examsubeval.presentation.dto.history.CodeReviewDetailResponse;
import com.dumva.examsubeval.presentation.dto.history.DebugDetailResponse;
import com.dumva.examsubeval.presentation.dto.history.IntentDetailResponse;
import com.dumva.examsubeval.presentation.dto.history.LastSubmissionStatusResponse;
import com.dumva.examsubeval.presentation.dto.history.SubmissionHistoryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Exam Submission History", description = "시험 모드 제출 기록 API")
@Slf4j
@RestController
@RequestMapping("/api/v1/exam-submissions/history")
@RequiredArgsConstructor
public class SubmissionHistoryController {
    private final SubmissionHistoryService submissionHistoryService;

    @Operation(
            summary = "특정 문제에 대한 모든 제출 내역 조회",
            description = "응시자가 특정 문제의 모든 제출 기록을 조회합니다. problemNo는 화면에 보이는 문제 번호입니다."
    )
    @GetMapping("/{examId}/{problemNo}")
    public ApiResponse<SubmissionHistoryResponse> getSubmissionHistories(
            @PathVariable Long examId,
            @PathVariable Long problemNo
    ) {
        Long candidateId = UserContextHolder.getUserId();
        SubmissionHistoryResponse histories = submissionHistoryService.getSubmissionHistories(examId, candidateId, problemNo);
        return ApiResponse.ok(histories);
    }

    @Operation(
            summary = "코드 리뷰 제출 내역 상세 조회",
            description = "응시자가 본인의 특정 코드 리뷰 제출물의 상세 내용을 조회합니다."
    )
    @GetMapping("/detail/code-review/{submissionId}")
    public ApiResponse<CodeReviewDetailResponse> getCodeReviewSubmissionDetail(
            @PathVariable String submissionId
    ) {
        Long candidateId = UserContextHolder.getUserId();
        CodeReviewDetailResponse detail = submissionHistoryService.getCodeReviewSubmissionDetail(submissionId, candidateId);
        return ApiResponse.ok(detail);
    }

    @Operation(
            summary = "의도 추론 제출 내역 상세 조회",
            description = "응시자가 본인의 특정 의도 추론 제출물의 상세 내용을 조회합니다."
    )
    @GetMapping("/detail/intent/{submissionId}")
    public ApiResponse<IntentDetailResponse> getIntentSubmissionDetail(
            @PathVariable String submissionId
    ) {
        Long candidateId = UserContextHolder.getUserId();
        IntentDetailResponse detail = submissionHistoryService.getIntentSubmissionDetail(submissionId, candidateId);
        return ApiResponse.ok(detail);
    }

    @Operation(
            summary = "과제 제출 내역 상세 조회",
            description = "응시자가 본인의 특정 과제 제출물의 상세 내용을 조회합니다."
    )
    @GetMapping("/detail/assignment/{submissionId}")
    public ApiResponse<AssignmentDetailResponse> getAssignmentSubmissionDetail(
            @PathVariable String submissionId
    ) {
        Long candidateId = UserContextHolder.getUserId();
        AssignmentDetailResponse detail = submissionHistoryService.getAssignmentSubmissionDetail(submissionId, candidateId);
        return ApiResponse.ok(detail);
    }

    @Operation(
            summary = "디버깅 제출 내역 상세 조회",
            description = "응시자가 본인의 특정 디버깅 제출물의 상세 내용을 조회합니다."
    )
    @GetMapping("/detail/debug/{submissionId}")
    public ApiResponse<DebugDetailResponse> getDebugSubmissionDetail(
            @PathVariable String submissionId
    ) {
        Long candidateId = UserContextHolder.getUserId();
        DebugDetailResponse detail = submissionHistoryService.getDebugSubmissionDetail(submissionId, candidateId);
        return ApiResponse.ok(detail);
    }

    @Operation(
            summary = "특정 문제의 최근 제출 상태 조회",
            description = "응시자가 특정 문제의 가장 최근 제출 상태를 조회합니다. " +
                    "ASSIGNMENT/DEBUG는 passed가 true/false, CODE_REVIEW/INTENT는 null, 미제출은 submitted=false입니다."
    )
    @GetMapping("/{examId}/{problemId}/last")
    public ApiResponse<LastSubmissionStatusResponse> getLastSubmissionStatus(
            @PathVariable Long examId,
            @PathVariable Long problemId
    ) {
        Long candidateId = UserContextHolder.getUserId();
        LastSubmissionStatusResponse status = submissionHistoryService.getLastSubmissionStatus(examId, candidateId, problemId);
        return ApiResponse.ok(status);
    }
}
