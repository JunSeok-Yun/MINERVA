package com.dumva.problem.core.problem.presentation;

import com.dumva.common.context.UserContextHolder;
import com.dumva.common.response.ApiResponse;
import com.dumva.problem.core.problem.application.ProblemCommonService;
import com.dumva.problem.core.problem.application.dto.query.ProblemOffsetPageResponse;
import com.dumva.problem.core.problem.presentation.dto.MyProblemResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "내 문제", description = "자신이 등록한 문제 조회 API")
@RestController
@RequestMapping("/api/v1/problems/me")
@RequiredArgsConstructor
public class ProblemController {

    private final ProblemCommonService problemCommonService;

    @Operation(
            summary = "내가 등록한 문제 목록 조회",
            description = "현재 로그인한 사용자가 등록한 모든 문제를 최신순으로 조회합니다."
            )
    @GetMapping("")
    public ApiResponse<ProblemOffsetPageResponse<MyProblemResponse>> getMyProblems(
            @Parameter(description = "페이지 번호 (0부터 시작)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "페이지 크기", example = "20")
            @RequestParam(defaultValue = "20") int size
    ) {

        String userEmail = UserContextHolder.getNickname();

        ProblemOffsetPageResponse<MyProblemResponse> myProblems =
                problemCommonService.getMyProblems(userEmail, page, size);

        return ApiResponse.ok(myProblems);
    }
}
