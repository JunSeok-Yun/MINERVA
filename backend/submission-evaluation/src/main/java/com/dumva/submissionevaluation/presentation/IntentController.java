package com.dumva.submissionevaluation.presentation;

import com.dumva.common.context.UserContextHolder;
import com.dumva.common.response.ApiResponse;
import com.dumva.submissionevaluation.application.IntentEvaluationService;
import com.dumva.submissionevaluation.presentation.dto.intent.IntentRequest;
import com.dumva.submissionevaluation.presentation.dto.intent.IntentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@Tag(name = "Intent", description = "의도 평가 API")
@RestController
@RequestMapping("/api/v1/evaluations")
@RequiredArgsConstructor
public class IntentController {
    private final IntentEvaluationService intentEvaluationService;

    @Operation(
            summary = "코드 의도 평가",
            description = "사용자가 작성한 코멘트를 평가합니다."
    )
    @PostMapping("/intent/{problemId}")
    public CompletableFuture<ApiResponse<IntentResponse>> getIntentResponse(
            @Parameter(description = "문제 ID", required = true, example = "1")
            @PathVariable Long problemId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "사용자 의도 요청 정보 (userComments)",
                    required = true
            )
            @RequestBody IntentRequest intentRequest
    ) {
        return intentEvaluationService.evaluate(problemId, UserContextHolder.getUserId(), UserContextHolder.getNickname(), intentRequest.toUserIntents())
                .thenApply(result -> ApiResponse.ok(IntentResponse.from(result)));
    }
}
