package com.dumva.submissionevaluation.presentation;

import com.dumva.common.response.ApiResponse;
import com.dumva.submissionevaluation.application.StatisticsService;
import com.dumva.submissionevaluation.presentation.dto.StatisticsResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Statistics", description = "제출 통계 API")
@RestController
@RequestMapping("/api/v1/submissions/statistics")
@RequiredArgsConstructor
public class StatisticsController {
    private final StatisticsService statisticsService;

    @Operation(
            summary = "문제 통계 조회",
            description = "단일 또는 여러 문제의 통계를 조회합니다. 요청한 순서대로 반환되며, userId가 있으면 해당 사용자의 풀이 여부가 포함됩니다."
    )
    @GetMapping("")
    public ApiResponse<List<StatisticsResponse>> getProblemStatistics(
            @Parameter(
                    description = "문제 ID 목록 (쉼표로 구분). 단일 문제도 가능",
                    required = true,
                    example = "1001, 1002"
            )
            @RequestParam List<Long> problemIds,
            @Parameter(description = "사용자 ID")
            @RequestParam(required = false) Long userId
    ) {
        List<StatisticsResponse> statistics = statisticsService.getProblemStatistics(problemIds, userId);
        return ApiResponse.ok(statistics);
    }
}