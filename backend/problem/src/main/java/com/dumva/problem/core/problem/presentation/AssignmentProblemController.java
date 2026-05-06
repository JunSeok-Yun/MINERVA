package com.dumva.problem.core.problem.presentation;

import com.dumva.common.context.UserContextHolder;
import com.dumva.common.response.ApiResponse;
import com.dumva.common.response.ResponseCode;
import com.dumva.problem.core.problem.application.dto.assignment.AssignmentProblemCreateCommand;

import com.dumva.problem.core.problem.application.dto.assignment.AssignmentProblemDetailResult;
import com.dumva.problem.core.problem.application.dto.assignment.AssignmentSolutionResponse;
import com.dumva.problem.core.problem.application.dto.query.ProblemOffsetPageResponse;
import com.dumva.problem.core.problem.application.dto.query.ProblemSearchRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.dumva.problem.core.problem.application.AssignmentProblemService;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

@Tag(name = "과제 문제", description = "과제형 문제 생성 API")
@RestController
@RequestMapping("/api/v1/problems/assignment")
@RequiredArgsConstructor
public class AssignmentProblemController {

    private final AssignmentProblemService assignmentProblemService;

    @Operation(
        summary = "과제 문제 검색",
        description = "검색어·태그·언어·제출상태 조건으로 과제문제를 페이지 단위로 조회합니다."
    )
    @GetMapping("")
    public ApiResponse<ProblemOffsetPageResponse> getAssignmentProblems(
            @ParameterObject ProblemSearchRequest request) {

        ProblemOffsetPageResponse assignmentProblem =  assignmentProblemService.getAssignmentProblems(request);

        return ApiResponse.ok(assignmentProblem);
    }

    @Operation(
        summary = "과제 문제 상세 조회",
        description = "문제 본문과 PROBLEM 타입 파일 정보를 포함한상세 정보를 반환합니다."
    )
    @GetMapping("/{problemId}/details")
    public ApiResponse<AssignmentProblemDetailResult> getAssignmentProblemDetail(
            @Parameter(description = "문제 ID", required = true)
            @PathVariable Long problemId) {

        AssignmentProblemDetailResult result = assignmentProblemService.getAssignmentProblemDetail(problemId);

        return ApiResponse.ok(result);
    }

    @Operation(
        summary = "과제 문제 등록",
        description = "파일 트리와 테스트케이스 정보를 포함한 과제형 문제를 등록합니다.",
        responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "201",
                description = "문제가 성공적으로 생성됨",
                content = @Content(schema = @Schema(implementation = ApiResponse.class))
            )
        }
    )
    @PostMapping("")
    public ApiResponse<Void> createAssignmentProblem(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "과제 문제 생성 요청 본문",
                required = true
            )
            @RequestBody AssignmentProblemCreateCommand command){

        Long userId = UserContextHolder.getUserId();
        String userName = UserContextHolder.getNickname();
        String userEmail = UserContextHolder.getNickname();
        assignmentProblemService.createAssignmentProblem(command, userId, userName, userEmail);

        return ApiResponse.of(ResponseCode.CREATED);
    }

    @Operation(
            summary = "과제 문제 정답 조회",
            description = "과제 문제의 Solution 프로젝트파일들을 조회합니다. 채점 서비스에서 사용됩니다."
    )
    @GetMapping("/{problemId}")
    public ApiResponse<AssignmentSolutionResponse> getAssignmentSolution(
            @Parameter(description = "문제 ID", required = true)
            @PathVariable Long problemId
    ) {
        AssignmentSolutionResponse response = assignmentProblemService.getAssignmentSolution(problemId);

        return ApiResponse.ok(response);
    }
}
