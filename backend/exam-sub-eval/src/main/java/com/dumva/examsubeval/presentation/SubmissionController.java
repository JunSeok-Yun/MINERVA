package com.dumva.examsubeval.presentation;

import com.dumva.common.context.UserContextHolder;
import com.dumva.common.response.ApiResponse;
import com.dumva.examsubeval.application.AssignmentService;
import com.dumva.examsubeval.application.SseJobProcessService;
import com.dumva.examsubeval.application.SubmissionService;
import com.dumva.examsubeval.application.DebugService;
import com.dumva.examsubeval.presentation.dto.submission.*;
import com.dumva.examsubeval.presentation.util.ErrorParser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.concurrent.CompletableFuture;

@Tag(name = "Exam Submission", description = "시험 모드 제출 API")
@Slf4j
@RestController
@RequestMapping("/api/v1/exam-submissions")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;
    private final DebugService debugService;
    private final SseJobProcessService sseJobProcessService;
    private final AssignmentService assignmentService;

    @Operation(
            summary = "코드 리뷰 문제 제출",
            description = "응시자가 코드 리뷰 문제의 리뷰 코멘트를 제출합니다."
    )
    @PostMapping("/code-review")
    public ApiResponse<SubmissionResponse> submitCodeReview(
            @RequestBody SubmitCodeReviewRequest request
    ) {
        Long candidateId = UserContextHolder.getUserId();
        String candidateName = UserContextHolder.getName();
        String candidateEmail = UserContextHolder.getNickname();

        var result = submissionService.submitCodeReview(
                request.toCommand(candidateId, candidateName, candidateEmail)
        );

        return ApiResponse.ok(SubmissionResponse.from(result));
    }

    @Operation(
            summary = "의도 파악 문제 제출",
            description = "응시자가 의도 파악 문제의 설명 코멘트를 제출합니다."
    )
    @PostMapping("/intent")
    public ApiResponse<SubmissionResponse> submitIntent(
            @RequestBody SubmitIntentRequest request
    ) {
        Long candidateId = UserContextHolder.getUserId();
        String candidateName = UserContextHolder.getName();
        String candidateEmail = UserContextHolder.getNickname();

        var result = submissionService.submitIntent(
                request.toCommand(candidateId, candidateName, candidateEmail)
        );

        return ApiResponse.ok(SubmissionResponse.from(result));
    }

    @Operation(
            summary = "과제 문제 제출",
            description = "응시자가 과제 문제의 파일을 제출합니다."
    )
    @PostMapping("/assignment")
    public CompletableFuture<ApiResponse<SubmissionAssignmentResponse>> submitAssignment(
            @RequestBody SubmitAssignmentRequest request
    ) {
        Long candidateId = UserContextHolder.getUserId();
        String candidateName = UserContextHolder.getName();
        String candidateEmail = UserContextHolder.getNickname();

        var result = assignmentService.submitAssignment(
                request.toCommand(candidateId, candidateName, candidateEmail)
        );
        return result.thenApply(res -> ApiResponse.ok(SubmissionAssignmentResponse.from(res)));
    }

    @Operation(
            summary = "디버깅 문제 제출",
            description = "응시자가 디버깅 문제의 파일을 제출하고 테스트 결과를 SSE로 실시간 받습니다."
    )
    @PostMapping(value = "/debugging", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter submitDebug(
            @RequestBody SubmitDebugRequest request
    ) {
        Long candidateId = UserContextHolder.getUserId();
        String candidateName = UserContextHolder.getName();
        String candidateEmail = UserContextHolder.getNickname();

        String jobId = request.getProblemId() + "-" + System.currentTimeMillis();
        SseEmitter emitter = sseJobProcessService.create(jobId);

        try {
            debugService.submitDebug(
                request.toCommand(candidateId, candidateName, candidateEmail, jobId)
            ).exceptionally(ex -> {
                String json = ErrorParser.toJson(ErrorParser.parse(ex.getMessage()));
                sseJobProcessService.send(jobId, "error", json);
                sseJobProcessService.cancel(jobId);
                return null;
            });
        } catch (Exception e) {
            emitter.completeWithError(e);
        }

        return emitter;
    }
}