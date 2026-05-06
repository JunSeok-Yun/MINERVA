package com.dumva.problem.core.problem.presentation;

import com.dumva.common.context.UserContextHolder;
import com.dumva.common.response.ApiResponse;
import com.dumva.common.response.ResponseCode;
import com.dumva.problem.core.problem.application.dto.intent.IntentProblemCreateCommand;
import com.dumva.problem.core.problem.application.dto.intent.IntentProblemResult;
import com.dumva.problem.core.problem.application.dto.intent.IntentSolutionResult;
import com.dumva.problem.core.problem.application.IntentProblemService;
import com.dumva.problem.core.problem.application.dto.query.ProblemOffsetPageResponse;
import com.dumva.problem.core.problem.application.dto.query.ProblemSearchRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

@Tag(name = "의도 문제", description = "의도 파악 문제 목록/생성/조회 API")
@RestController
@RequestMapping("/api/v1/problems/intent")
@RequiredArgsConstructor
public class IntentProblemController {

    private final IntentProblemService intentProblemService;

     @Operation(
        summary = "의도 문제 검색",
        description = "검색/태그/언어/제출상태 필터를 이용해 의도 파악 문제를 페이징 조회합니다."
    )
    @GetMapping("")
    public ApiResponse<ProblemOffsetPageResponse> getIntentProblems(
            @ParameterObject ProblemSearchRequest request) {
        // TODO: request ->  command로 랩핑하는 로직 추후에 기능 구현 완료 후 작성 예정
        return ApiResponse.ok(intentProblemService.getIntentProblems(request));
    }

    @Operation(
        summary = "의도 문제 등록",
        description = "질문-답변 목록과 하이라이트 정보를 기반으로 의도형 문제를 생성합니다.",
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "201",
                description = "문제가 성공적으로 생성됨",
                content = @Content(schema = @Schema(implementation = ApiResponse.class))
            )
        }
    )
    @PostMapping("")
    public ApiResponse<Void> createIntentProblem(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "의도 문제 생성 요청 본문",
                required = true
            )
            @RequestBody IntentProblemCreateCommand command) {

        Long userId = UserContextHolder.getUserId();
        String userName = UserContextHolder.getNickname();
        String userEmail = UserContextHolder.getNickname();
        intentProblemService.createIntentProblem(command, userId, userName, userEmail);

        return ApiResponse.of(ResponseCode.CREATED);
    }

    @Operation(
        summary = "의도 문제 정답 조회",
        description = "문제 ID에 해당하는 질문 번호별 정답을 반환합니다."
    )
    @GetMapping("/{problemId}")
    public ApiResponse<IntentSolutionResult> getIntentSolution(
            @Parameter(description = "문제 ID", required = true)
            @PathVariable Long problemId
    ) {

        IntentSolutionResult result = intentProblemService.getIntentSolution(problemId);

        return ApiResponse.ok(result);
    }

    @Operation(
        summary = "의도 문제 상세 조회",
        description = "문제 본문, 작성자, 하이라이트 라인 정보를 포함한 상세 데이터를 반환합니다."
    )
    @GetMapping("/{problemId}/details")
    public ApiResponse<IntentProblemResult> getIntentProblemDetails(
             @Parameter(description = "문제 ID", required = true)
            @PathVariable Long problemId
    ) {
        // TODO: 리팩토링 진행할 때 같이 수정 진행 예정
        IntentProblemResult result = intentProblemService.getIntentProblemDetails(problemId);

        return ApiResponse.ok(result);
    }
}
