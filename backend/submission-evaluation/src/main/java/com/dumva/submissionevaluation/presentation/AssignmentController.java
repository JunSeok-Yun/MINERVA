package com.dumva.submissionevaluation.presentation;

import com.dumva.common.context.UserContextHolder;
import com.dumva.common.response.ApiResponse;
import com.dumva.submissionevaluation.application.AssignmentEvaluationService;
import com.dumva.submissionevaluation.application.TestValidateService;
import com.dumva.submissionevaluation.application.dto.assignment.AssignmentEvaluationResult;
import com.dumva.submissionevaluation.presentation.dto.assignment.AssignmentRequest;
import com.dumva.submissionevaluation.presentation.dto.assignment.AssignmentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@Tag(name = "Assignment", description = "과제 테스트 평가 API")
@RestController
@RequestMapping("/api/v1/evaluations/assignment")
@RequiredArgsConstructor
public class AssignmentController {
    private final AssignmentEvaluationService assignmentEvaluationService;
    private final TestValidateService  testValidateService;

    /**
     * Junit 채점 프로젝트 실행
     */
    @Operation(summary = "과제 테스트 평가", description = "사용자가 작성한 폴더 구조의 프로젝트를 평가합니다. 테스트 케이스 목록과, 다 맞추면 pass / 하나라도 틀리면 fail로 처리됩니다.")
    @PostMapping("/{problemId}")
    public CompletableFuture<ApiResponse<AssignmentResponse>> evaluateAssignment(
            @PathVariable("problemId") Long problemId,
            @RequestBody AssignmentRequest assignmentRequest)
    {
        CompletableFuture<AssignmentEvaluationResult> result = assignmentEvaluationService.evaluate(
                problemId,
                UserContextHolder.getUserId(),
                UserContextHolder.getNickname(),
                assignmentRequest.toCommand());
        return result.thenApply(res -> ApiResponse.ok(AssignmentResponse.from(res)));
    }

    @Operation(summary = "과제 테스트 문제 검증", description = "문제 등록 전, 작성자가 등록한 답안이 올바른지 검증하기 위한 API")
    @PostMapping("/validate")
    public CompletableFuture<ApiResponse<AssignmentResponse>> validateAssignment(
            @RequestBody AssignmentRequest assignmentRequest
    ) {
        CompletableFuture<AssignmentEvaluationResult> result = testValidateService.validateAssignment(assignmentRequest.toCommand());
        return result.thenApply(res -> ApiResponse.ok(AssignmentResponse.from(res)));
    }
}
