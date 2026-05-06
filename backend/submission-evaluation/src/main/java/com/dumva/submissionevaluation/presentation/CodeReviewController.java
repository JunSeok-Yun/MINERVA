package com.dumva.submissionevaluation.presentation;

import com.dumva.common.context.UserContextHolder;
import com.dumva.common.response.ApiResponse;
import com.dumva.submissionevaluation.application.CodeReviewEvaluationService;
import com.dumva.submissionevaluation.presentation.dto.codereview.CodeReviewRequest;
import com.dumva.submissionevaluation.presentation.dto.codereview.CodeReviewResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@Tag(name = "Code Review", description = "코드 리뷰 평가 API")
@Slf4j
@RestController
@RequestMapping("/api/v1/evaluations/code-review")
@RequiredArgsConstructor
public class CodeReviewController {

    private final CodeReviewEvaluationService codeReviewService;

    @Operation(summary = "코드 리뷰 평가", description = "사용자가 작성한 코드 리뷰 코멘트를 평가합니다. 코어 문제와 전체 문제에 대한 정답 수와 통과 여부를 반환합니다.")
    @PostMapping("/{problemId}")
    public CompletableFuture<ApiResponse<CodeReviewResponse>> evaluateCodeReview(
            @Parameter(description = "문제 ID", required = true, example = "1")
            @PathVariable Long problemId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "사용자 코드 리뷰 요청 정보 (userComments)",
                    required = true)
            @RequestBody CodeReviewRequest request
    ) {
        return codeReviewService.evaluate(problemId, UserContextHolder.getUserId(), UserContextHolder.getNickname(), request.toUserComments())
                .thenApply(result -> ApiResponse.ok(CodeReviewResponse.from(result)));
    }
}