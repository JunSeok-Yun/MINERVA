package com.dumva.submissionevaluation.presentation;

import com.dumva.common.context.UserContextHolder;
import com.dumva.common.response.ApiResponse;
import com.dumva.submissionevaluation.application.DebugEvaluationService;
import com.dumva.submissionevaluation.application.SseJobProcessService;
import com.dumva.submissionevaluation.application.TestValidateService;
import com.dumva.submissionevaluation.application.dto.debug.DebugEvaluationResult;
import com.dumva.submissionevaluation.presentation.dto.debug.DebugRequest;
import com.dumva.submissionevaluation.presentation.dto.debug.DebugResponse;
import com.dumva.submissionevaluation.presentation.dto.debug.DebugValidateRequest;
import com.dumva.submissionevaluation.presentation.util.ErrorParser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.concurrent.CompletableFuture;


@Tag(name = "Debug", description = "디버그 테스트 평가 API")
@RestController
@RequestMapping("/api/v1/evaluations/debugging")
@RequiredArgsConstructor
public class DebugController {
    private final DebugEvaluationService debugEvaluationService;
    private final SseJobProcessService sseJobProcessService;
    private final TestValidateService testValidateService;

    @Operation(summary = "디버그 테스트 평가", description = "사용자가 작성한 폴더 구조의 프로젝트를 입출력 비교로 평가합니다. 다 맟주면 pass / 하나라도 틀리면 fail로 처리됩니다.")
    @PostMapping(value = "/{problemId}" , produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter evaluateDebug(
            @PathVariable("problemId") Long problemId,
            @RequestBody DebugRequest request)
    {
        String jobId = problemId + "-" + System.currentTimeMillis();
        SseEmitter emitter = sseJobProcessService.create(jobId);
        try {
            debugEvaluationService.evaluate(
                    problemId,
                    UserContextHolder.getUserId(),
                    UserContextHolder.getNickname(),
                    request.toCommand(jobId)
            ).exceptionally(ex -> {
                String raw = ex.getMessage();
                if (!raw.contains("DebugErrorResult[")) {
                    sseJobProcessService.send(jobId, "error", ex.getMessage());
                }
                String json = ErrorParser.toJson(ErrorParser.parse(raw));
                sseJobProcessService.send(jobId, "error", json);
                sseJobProcessService.cancel(jobId);
                return null;
            });
        } catch (Exception e) {
            emitter.completeWithError(e);
        }

        return emitter;
    }

    @Operation(summary = "디버깅 테스트 문제 검증", description = "문제 등록 전, 작성자가 등록한 답안이 올바른지 검증하기 위한 API")
    @PostMapping("/validate")
    public CompletableFuture<ApiResponse<DebugResponse>> validateDebug(@RequestBody DebugValidateRequest request) {
        String jobId = String.valueOf(System.currentTimeMillis());
        CompletableFuture<DebugEvaluationResult> result = testValidateService.validateDebug(request.toCommand(jobId));
        return result.thenApply(res -> ApiResponse.ok(DebugResponse.from(res)));
    }
}
