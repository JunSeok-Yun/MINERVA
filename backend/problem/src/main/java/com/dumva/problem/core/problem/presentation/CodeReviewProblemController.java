package com.dumva.problem.core.problem.presentation;

import com.dumva.common.context.UserContextHolder;
import com.dumva.common.response.ApiResponse;
import com.dumva.common.response.ResponseCode;
import com.dumva.problem.core.problem.application.CodeReviewProblemService;
import com.dumva.problem.core.problem.application.dto.codereview.*;
import com.dumva.problem.core.problem.application.dto.query.ProblemOffsetPageResponse;
import com.dumva.problem.core.problem.application.dto.query.ProblemSearchRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "코드 리뷰 문제", description = "코드 리뷰 문제 목록/생성/조회 API")
@RestController
@RequestMapping("/api/v1/problems/code-review")
@RequiredArgsConstructor
public class CodeReviewProblemController {

    private final CodeReviewProblemService codeReviewProblemService;

    @Operation(
        summary = "코드 리뷰 문제 검색",
        description = "검색어·태그·언어·제출상태 조건으로 코드 리뷰 문제를 페이지 단위로 조회합니다."
    )
    @GetMapping("")
    public ApiResponse<ProblemOffsetPageResponse> getCodeReviewProblems(
            @ParameterObject ProblemSearchRequest request) {
        return ApiResponse.ok(codeReviewProblemService.getCodeReviewProblems(request));
    }

    @Operation(
        summary = "코드 리뷰 문제 등록",
        description = "정답 라인 정보와 필수 합격 기준을 포함한 코드 리뷰 문제를 생성합니다.",
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "201",
                description = "문제가 성공적으로 생성됨",
                content = @Content(schema = @Schema(implementation = ApiResponse.class))
            )
        }
    )
    @PostMapping("")
    public ApiResponse<Void> createCodeReviewProblem(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "코드 리뷰 문제 생성 요청 본문",
                required = true
            )
            @RequestBody CodeReviewProblemCreateCommand command) {

        Long userId = UserContextHolder.getUserId();
        String userName = UserContextHolder.getNickname();
        String userEmail = UserContextHolder.getNickname();
        codeReviewProblemService.createCodeReviewProblem(command, userId, userName, userEmail);
        return ApiResponse.of(ResponseCode.CREATED);
    }

    @Operation(
        summary = "코드 리뷰 정답 조회",
        description = "문제 ID에 해당하는 정답 해설과 통과 기준을 반환합니다."
    )
    @GetMapping("/{problemId}")
    public ApiResponse<CodeReviewSolutionResult> getCodeReviewSolution(
            @Parameter(description = "문제 ID", required = true)
            @PathVariable Long problemId) {

        CodeReviewSolutionResult result = codeReviewProblemService.getCodeReviewSolution(problemId);
        return ApiResponse.ok(result);
    }

    @Operation(
        summary = "코드 리뷰 문제 상세 조회",
        description = "문제 본문과 약점 힌트 개수를 포함한 상세 정보를 반환합니다."
    )
    @GetMapping("/{problemId}/details")
    public ApiResponse<CodeReviewProblemResult> getCodeReviewDetails(
            @Parameter(description = "문제 ID", required = true)
            @PathVariable Long problemId) {

        CodeReviewProblemResult result = codeReviewProblemService.getCodeReviewDetails(problemId);
        return ApiResponse.ok(result);
    }
}
