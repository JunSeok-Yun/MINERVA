package com.dumva.examsubeval.presentation;

import com.dumva.common.response.ApiResponse;
import com.dumva.examsubeval.application.GradingService;
import com.dumva.examsubeval.presentation.dto.grading.ExamListResponse;
import com.dumva.examsubeval.presentation.dto.grading.ExamStatisticsResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;


@Tag(name = "Exam", description = "시험 관리 API")
@Slf4j
@RestController
@RequestMapping("/api/v1/exam-results")
@RequiredArgsConstructor
public class ExamController {

    private final GradingService gradingService;

    @Operation(
            summary = "시험 목록 조회",
            description = "모든 시험 정보와 응시자 현황을 조회합니다."
    )
    @GetMapping("/completed")
    public ApiResponse<ExamListResponse> getExamList() {
        var result = gradingService.getExamList();
        var response = ExamListResponse.from(result);

        return ApiResponse.ok(response);
    }

    @Operation(
            summary = "시험 통계 조회",
            description = "완료된 시험에 대한 통계 정보를 조회합니다. " +
                    "총 응시자 수, 합격/불합격자 수, 평균 정답 문제 수, 문제별 평균 정답 개수를 반환합니다."
    )
    @GetMapping("/{examId}/statistics")
    public ApiResponse<ExamStatisticsResponse> getExamStatistics(
            @Parameter(description = "시험 ID", required = true, example = "1")
            @PathVariable Long examId
    ) {
        var response = ExamStatisticsResponse.from(
                gradingService.getExamStatistics(examId)
        );
        return ApiResponse.ok(response);
    }
}
