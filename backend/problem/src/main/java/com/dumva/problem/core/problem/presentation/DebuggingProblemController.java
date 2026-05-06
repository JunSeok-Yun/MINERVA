package com.dumva.problem.core.problem.presentation;

import com.dumva.common.context.UserContextHolder;
import com.dumva.common.response.ApiResponse;
import com.dumva.common.response.ResponseCode;
import com.dumva.problem.core.problem.application.DebuggingProblemService;
import com.dumva.problem.core.problem.application.dto.debugging.DebuggingProblemCreateCommand;
import com.dumva.problem.core.problem.application.dto.debugging.DebuggingProblemDetailResult;
import com.dumva.problem.core.problem.application.dto.debugging.DebuggingSolutionResponse;
import com.dumva.problem.core.problem.application.dto.query.ProblemOffsetPageResponse;
import com.dumva.problem.core.problem.application.dto.query.ProblemSearchRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "디버깅 문제", description = "디버깅 문제 생성 API")
@RestController
@RequestMapping("/api/v1/problems/debugging")
@RequiredArgsConstructor
public class DebuggingProblemController {

    private final DebuggingProblemService debuggingProblemService;

    @Operation(
            summary = "디버깅 문제 목록 조회",
            description = "디버깅 문제 목록을 페이징하여 조회합니다.",
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = "200",
                            description = "문제 목록 조회 성공"
                    )
            }
    )
    @GetMapping("")
    public ApiResponse<ProblemOffsetPageResponse> getDebuggingProblems(
            @ModelAttribute ProblemSearchRequest request
    ) {

        ProblemOffsetPageResponse response = debuggingProblemService.getDebuggingProblems(request);

        return ApiResponse.ok(response);
    }


    @Operation(
            summary = "디버깅 문제 상세 조회",
            description = "디버깅 문제의 상세 정보를 조회합니다.",
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = "200",
                            description = "문제 상세 정보 조회 성공",
                            content = @Content(schema = @Schema(implementation =
                                    DebuggingProblemDetailResult.class))
                    )
            }
    )

    @GetMapping("/{problemId}/details")
    public ApiResponse<DebuggingProblemDetailResult> getDebuggingProblemDetail(
            @PathVariable Long problemId
    ) {

        DebuggingProblemDetailResult result = debuggingProblemService.getDebuggingProblemDetail(problemId);

        return ApiResponse.ok(result);
    }

    @Operation(
        summary = "디버깅 문제 등록",
        description = "제공된 코드 트리와 테스트케이스를 기반으로 디버깅 문제를 생성합니다.",
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "201",
                description = "문제가 성공적으로 생성됨",
                content = @Content(schema = @Schema(implementation = ApiResponse.class))
            )
        }
    )
    @PostMapping("")
    public ApiResponse<Void> createDebuggingProblem(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "디버깅 문제 생성 요청 본문",
                required = true
            )
            @RequestBody DebuggingProblemCreateCommand command) {

        Long userId = UserContextHolder.getUserId();
        String userName = UserContextHolder.getNickname();
        String userEmail = UserContextHolder.getNickname();
        debuggingProblemService.createDebuggingProblem(command, userId, userName, userEmail);
        return ApiResponse.of(ResponseCode.CREATED);
    }

    /**-
     * 디버깅 문제의 정답 조회 (채점 서비스용)
     */
    @Operation(
            summary = "디버깅 문제 정답 조회",
            description = "디버깅 문제의 모든 테스트케이스데이터를 조회합니다. 채점 서비스에서 사용됩니다."
    )
    @GetMapping("/{problemId}")
    public ApiResponse<DebuggingSolutionResponse> getDebugSolution(
            @Parameter(description = "문제 ID", required = true)
            @PathVariable Long problemId) {

        DebuggingSolutionResponse response = debuggingProblemService.getDebuggingSolution(problemId);

        return ApiResponse.ok(response);
    }
}
