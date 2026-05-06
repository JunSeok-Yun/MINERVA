package com.dumva.examsubeval.presentation;

import com.dumva.common.context.UserContextHolder;
import com.dumva.common.response.ApiResponse;
import com.dumva.examsubeval.application.GradingService;
import com.dumva.examsubeval.application.InitializationService;
import com.dumva.examsubeval.infrastructure.examploblem.ProblemClient;
import com.dumva.examsubeval.presentation.dto.exam.InitializeExamRequest;
import com.dumva.examsubeval.presentation.dto.exam.InitializeExamResponse;
import com.dumva.examsubeval.presentation.dto.grading.CandidateListResponse;
import com.dumva.examsubeval.presentation.dto.grading.GradeProblemRequest;
import com.dumva.examsubeval.presentation.dto.grading.GradingPageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Grading", description = "시험 채점 API")
@Slf4j
@RestController
@RequestMapping("/api/v1/grading")
@RequiredArgsConstructor
public class GradingController {

    private final InitializationService initializationService;
    private final GradingService gradingService;
    private final ProblemClient problemClient;

    @Operation(
            summary = "시험 종료 후 채점 준비 초기화",
            description = "시험이 종료되면 호출됩니다. " +
                    "1) 문제 정보를 불변 스냅샷으로 저장하여 채점 시점의 문제 정보를 유지하고, " +
                    "2) 모든 응시자의 최종 제출물을 기반으로 채점 정보를 초기화합니다."
    )
    @PostMapping("/initialization")
    public ApiResponse<InitializeExamResponse> initialize(
            @RequestBody InitializeExamRequest request
    ) {
        initializationService.initializeExam(request.toCommand(problemClient));

        return ApiResponse.ok(InitializeExamResponse.success());
    }

    @Operation(
            summary = "문제 채점",
            description = "담당자가 응시자의 문제를 채점합니다."
    )
    @PostMapping("/problems")
    public ApiResponse<Void> gradeProblem(
            @RequestBody GradeProblemRequest request
    ) {
        Long graderId = UserContextHolder.getUserId();

        gradingService.gradeProblem(request.toCommand(graderId));

        return ApiResponse.ok(null);
    }

    @Operation(
            summary = "시험 응시자 채점 현황 목록 조회",
            description = "시험 응시자의 모든 채점 현황을 조회합니다."
    )
    @GetMapping("/exams/{examId}/candidates")
    public ApiResponse<CandidateListResponse> getCandidateList(
            @Parameter(description = "시험 ID", required = true, example = "1")
            @PathVariable Long examId
    ) {
        var response = CandidateListResponse.from(
                gradingService.getCandidateList(examId)
        );
        return ApiResponse.ok(response);
    }

    @Operation(
            summary = "채점 페이지 조회",
            description = "특정 응시자의 시험 채점 페이지 정보를 조회합니다. " +
                    "문제 스냅샷, 응시자 제출물, 채점 정보를 조합하여 반환합니다."
    )
    @GetMapping("/exams/{examId}/{candidateId}")
    public ApiResponse<GradingPageResponse> getGradingPage(
            @Parameter(description = "시험 ID", required = true, example = "1")
            @PathVariable Long examId,
            @Parameter(description = "응시자 ID", required = true, example = "100")
            @PathVariable Long candidateId
    ) {
        var response = GradingPageResponse.from(
                gradingService.getGradingPage(examId, candidateId)
        );
        return ApiResponse.ok(response);
    }
}
