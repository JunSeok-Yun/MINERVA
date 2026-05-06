package com.dumva.submissionevaluation.presentation;

import com.dumva.common.context.UserContextHolder;
import com.dumva.common.response.ApiResponse;
import com.dumva.submissionevaluation.application.*;
import com.dumva.submissionevaluation.application.dto.KeysetCursor;
import com.dumva.submissionevaluation.application.dto.assignment.AssignmentSubmissionResult;
import com.dumva.submissionevaluation.application.dto.codereview.CodeReviewSubResult;
import com.dumva.submissionevaluation.application.dto.debug.DebugSubmissionResult;
import com.dumva.submissionevaluation.application.dto.intent.IntentSubResult;
import com.dumva.submissionevaluation.presentation.dto.PassedSubmissionsResponse;
import com.dumva.submissionevaluation.presentation.dto.SubmissionResponse;
import com.dumva.submissionevaluation.presentation.dto.assignment.AssignmentDetailResponse;
import com.dumva.submissionevaluation.presentation.dto.assignment.AssignmentSubmissionResponse;
import com.dumva.submissionevaluation.presentation.dto.codereview.CodeReviewDetailResponse;
import com.dumva.submissionevaluation.presentation.dto.codereview.CodeReviewSubResponse;
import com.dumva.submissionevaluation.presentation.dto.debug.DebugDetailResponse;
import com.dumva.submissionevaluation.presentation.dto.debug.DebugSubmissionResponse;
import com.dumva.submissionevaluation.presentation.dto.intent.IntentDetailResponse;
import com.dumva.submissionevaluation.presentation.dto.intent.IntentSubResponse;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Submission", description = "제출물 조회 API")
@Slf4j
@RestController
@RequestMapping("/api/v1/submissions")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

    private final CodeReviewEvaluationService codeReviewService;
    private final IntentEvaluationService intentService;
    private final AssignmentSubmissionService assignmentSubmissionService;
    private final DebugSubmissionService debugSubmissionService;


    @Operation(
            summary = "내가 푼 문제 내역 조회",
            description = "로그인한 사용자가 PASS한 모든 문제를 조회합니다. 문제 유형과 무관하게 PASS한 문제만 반환합니다."
    )
    @GetMapping("/passed")
    public ApiResponse<PassedSubmissionsResponse> getMyAllPassedSubmissions() {
        Long userId = UserContextHolder.getUserId();
        var response = submissionService.getMyAllPassedSubmissions(userId);
        return ApiResponse.ok(PassedSubmissionsResponse.from(response));
    }

    // TODO: 사용할 줄 알고 만들었는데 당장은 쓰는 곳이 없어서 Hidden 처리하고 추후 삭제하던지 하겠습니다.
    @Hidden
    @Operation(
            summary = "제출물 조회",
            description = "특정 문제의 제출물을 조회합니다. user_id가 있으면 해당 사용자의 제출물만, 없으면 모든 제출물을 반환합니다."
    )
    @GetMapping("/{problemId}")
    public ApiResponse<SubmissionResponse> getSubmissions(
            @Parameter(description = "문제 ID", required = true, example = "1")
            @PathVariable Long problemId,
            @Parameter(description = "사용자 ID (선택)", example = "1")
            @RequestParam(name = "userId", required = false) Long userId
    ) {
        var response = userId == null
                ? submissionService.getAllSubmissionsForProblem(problemId)
                : submissionService.getUserSubmissionsForProblem(problemId, userId);

        return ApiResponse.ok(SubmissionResponse.from(response));
    }

    @Operation(
            summary = "코드 리뷰 제출 내역 조회",
            description = "특정 문제에 대한 코드 리뷰 제출 내역을 조회합니다." +
                    " userNickname이 있으면 해당 사용자의 PASS만, 없으면 전체 사용자의 PASS만 조회합니다."
    )
    @GetMapping("/code-review/{problemId}")
    public ApiResponse<List<CodeReviewSubResponse>> getAllCodeReviewSubmissions(
            @Parameter(description = "문제 ID", required = true, example = "1")
            @PathVariable Long problemId,
            @Parameter(description = "사용자 닉네임")
            @RequestParam(name = "userNickname", required = false) String userNickname,
            @Parameter(description = "페이지의 마지막 제출 ID")
            @RequestParam(name = "lastSubmissionId", required = false) Long lastSubmissionId
    ) {
        KeysetCursor cursor = KeysetCursor.of(lastSubmissionId);
        List<CodeReviewSubResult> results = codeReviewService.getCodeReviewSubmissions(problemId, userNickname, cursor);
        List<CodeReviewSubResponse> responses = results.stream()
                .map(CodeReviewSubResponse::from)
                .toList();
        return ApiResponse.ok(responses);
    }

    @Operation(
            summary = "내 코드 리뷰 제출 내역 조회",
            description = "특정 문제에 대한 자신의 코드 리뷰 제출 내역을 조회합니다." +
                    " 본인의 모든 제출(PASS/FAIL)을 조회합니다."
    )
    @GetMapping("/code-review/{problemId}/mine")
    public ApiResponse<List<CodeReviewSubResponse>> getCodeReviewSubmissions(
            @Parameter(description = "문제 ID", required = true, example = "1")
            @PathVariable Long problemId,
            @Parameter(description = "페이지의 마지막 제출 ID")
            @RequestParam(name = "lastSubmissionId", required = false) Long lastSubmissionId
    ) {
        Long userId = UserContextHolder.getUserId();
        KeysetCursor cursor = KeysetCursor.of(lastSubmissionId);
        List<CodeReviewSubResult> results = codeReviewService.getMyCodeReviewSubmissions(problemId, userId, cursor);
        List<CodeReviewSubResponse> responses = results.stream()
                .map(CodeReviewSubResponse::from)
                .toList();
        return ApiResponse.ok(responses);
    }

    @Operation(summary = "코드 리뷰 제출 답안 상세 조회", description = "사용자가 제출한 답안 상세를 조회합니다.")
    @GetMapping("/code-review/detail/{submissionId}")
    public ApiResponse<CodeReviewDetailResponse> getCodeReviewDetail(
            @Parameter(description = "제출 ID", required = true)
            @PathVariable Long submissionId
    ) {
        Long userId = UserContextHolder.getUserId();
        var result = codeReviewService.getCodeReviewDetail(submissionId, userId);
        return ApiResponse.ok(CodeReviewDetailResponse.from(result));
    }

    @Operation(
            summary = "의도 평가 다른 사람의 제출 내역 조회",
            description = "특정 문제에 대한 의도 평가 제출 내역을 조회합니다." +
                    " userNickname이 있으면 해당 사용자의 PASS만, 없으면 전체 사용자의 PASS만 조회합니다."
    )
    @GetMapping("/intent/{problemId}")
    public ApiResponse<List<IntentSubResponse>> getAllIntentSubmissions(
            @Parameter(description = "문제 ID", required = true, example = "1")
            @PathVariable Long problemId,
            @Parameter(description = "사용자 닉네임 (선택)")
            @RequestParam(name = "userNickname", required = false) String userNickname,
            @Parameter(description = "페이지의 마지막 제출 ID")
            @RequestParam(name = "lastSubmissionId", required = false) Long lastSubmissionId
    ) {
        KeysetCursor cursor = KeysetCursor.of(lastSubmissionId);
        List<IntentSubResult> results = intentService.getIntentSubmissions(problemId, userNickname, cursor);
        List<IntentSubResponse> responses = results.stream()
                .map(IntentSubResponse::from)
                .toList();
        return ApiResponse.ok(responses);
    }

    @Operation(
            summary = "내 의도 평가 제출 내역 조회",
            description = "특정 문제에 대한 자신의 의도 평가 제출 내역을 조회합니다." +
                    " 본인의 모든 제출(PASS/FAIL)을 조회합니다."
    )
    @GetMapping("/intent/{problemId}/mine")
    public ApiResponse<List<IntentSubResponse>> getIntentSubmissions(
            @Parameter(description = "문제 ID", required = true, example = "1")
            @PathVariable Long problemId,
            @Parameter(description = "페이지의 마지막 제출 ID")
            @RequestParam(name = "lastSubmissionId", required = false) Long lastSubmissionId
    ) {
        Long userId = UserContextHolder.getUserId();
        KeysetCursor cursor = KeysetCursor.of(lastSubmissionId);
        List<IntentSubResult> results = intentService.getMyIntentSubmissions(problemId, userId, cursor);
        List<IntentSubResponse> responses = results.stream()
                .map(IntentSubResponse::from)
                .toList();
        return ApiResponse.ok(responses);
    }

    @Operation(summary = "의도 평가 제출 답안 상세 조회", description = "사용자가 제출한 답안 상세를 조회합니다.")
    @GetMapping("/intent/detail/{submissionId}")
    public ApiResponse<IntentDetailResponse> getIntentDetail(
            @Parameter(description = "제출 ID", required = true)
            @PathVariable Long submissionId
    ) {
        Long userId = UserContextHolder.getUserId();
        var result = intentService.getIntentDetail(submissionId, userId);
        return ApiResponse.ok(IntentDetailResponse.from(result));
    }

    @Operation(summary = "내 과제 테스트 제출 내역 조회", description = "본인의 모든 제출(PASS/FAIL)을 조회합니다.")
    @GetMapping("/assignment/{problemId}/mine")
    public ApiResponse<List<AssignmentSubmissionResponse>> getAssignmentSubmissions (
            @PathVariable("problemId") Long problemId
    ) {
        List<AssignmentSubmissionResult> result = assignmentSubmissionService.getMyAssignmentSubmission(UserContextHolder.getUserId(), problemId);
        return ApiResponse.ok(result.stream().map(AssignmentSubmissionResponse::from).toList());
    }

    @Operation(
            summary = "과제 테스트 다른 사람의 제출 내역 조회",
            description = "특정 문제에 대한 과제 테스트 제출 내역을 조회합니다." +
                    "userNickname이 있으면 해당 사용자의 PASS만, 없으면 전체 사용자의 PASS만 조회합니다."
    )
    @GetMapping("/assignment/{problemId}")
    public ApiResponse<List<AssignmentSubmissionResponse>> getOthersAssignmentSubmissions(
            @PathVariable("problemId") Long problemId,
            @RequestParam(name = "userNickname", required = false) String userNickname
    ) {
        List<AssignmentSubmissionResult> result = assignmentSubmissionService.getOthersAssignmentSubmission(problemId, userNickname);
        return ApiResponse.ok(result.stream().map(AssignmentSubmissionResponse::from).toList());
    }

    @Operation(summary = "과제 테스트 제출 답안 상세 조회", description = "사용자가 제출한 답안 상세를 조회합니다.")
    @GetMapping("/assignment/detail/{submissionId}")
    public ApiResponse<AssignmentDetailResponse> getAssignmentDetail(
            @PathVariable("submissionId") Long submissionId
    ) {
        Long userId = UserContextHolder.getUserId();
        var result = assignmentSubmissionService.getDetail(submissionId, userId);
        return ApiResponse.ok(AssignmentDetailResponse.from(result));
    }

    @Operation(summary = "내 디버깅 테스트 제출 내역 조회", description = "본인의 모든 제출(PASS/FAIL)을 조회합니다.")
    @GetMapping("/debugging/{problemId}/mine")
    public ApiResponse<List<DebugSubmissionResponse>> getMyDebugSubmissions (
            @PathVariable("problemId") Long problemId
    ) {
        List<DebugSubmissionResult> result = debugSubmissionService.getMyDebugSubmissions(UserContextHolder.getUserId(), problemId);
        return ApiResponse.ok(result.stream().map(DebugSubmissionResponse::from).toList());
    }

    @Operation(
            summary = "디버깅 테스트 다른 사람의 제출 내역 조회",
            description = "특정 문제에 대한 디버깅 테스트 제출 내역을 조회합니다." +
                    "userNickname이 있으면 해당 사용자의 PASS만, 없으면 전체 사용자의 PASS만 조회합니다."
    )
    @GetMapping("/debugging/{problemId}")
    public ApiResponse<List<DebugSubmissionResponse>> getOthersDebugSubmissions(
            @PathVariable("problemId") Long problemId,
            @RequestParam(name = "userNickname", required = false) String userNickname
    ) {
        List<DebugSubmissionResult> result = debugSubmissionService.getOthersDebugSubmission(problemId, userNickname);
        return ApiResponse.ok(result.stream().map(DebugSubmissionResponse::from).toList());
    }

    @Operation(summary = "디버깅 테스트 제출 답안 상세 조회", description = "사용자가 제출한 답안 상세를 조회합니다.")
    @GetMapping("/debugging/detail/{submissionId}")
    public ApiResponse<DebugDetailResponse> getDebugDetail(
            @PathVariable("submissionId") Long submissionId
    ) {
        Long userId = UserContextHolder.getUserId();
        var result = debugSubmissionService.getDetail(submissionId, userId);
        return ApiResponse.ok(DebugDetailResponse.from(result));
    }
}