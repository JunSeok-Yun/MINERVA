package com.dumva.problem.core.problem.infrastructure.submission;

import com.dumva.common.response.ApiResponse;
import com.dumva.problem.core.problem.infrastructure.submission.dto.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class SubmissionEvaluationClient {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private final WebClient webClient;

    public SubmissionEvaluationClient(
            WebClient.Builder webClientBuilder,
            @Value("${submission.evaluation.api.url}") String baseUrl
    ) {
        this.webClient = webClientBuilder
                .baseUrl(baseUrl)
                .build();
    }

    /**
     * 문제 상세 조회용 통계 정보 (사용자별 제출 상태 포함)
     *
     * @param problemId 문제 ID
     * @param userId    현재 사용자 ID (null 가능)
     * @return 통계 정보 (총 제출 수, 통과 수, 통과율, 사용자 제출 상태, 마지막 제출 시간)
     */
    public ProblemDetailStatistics fetchProblemDetailStatistics(Long problemId, Long userId){

        ApiResponse<List<StatisticsResponse>> statsResponse = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/v1/submissions/statistics")
                        .queryParam("problemIds", problemId)
                        .queryParam("userId", userId)
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<ApiResponse<List<StatisticsResponse>>>() {})
                .timeout(TIMEOUT)
                .block();
        if (statsResponse == null || statsResponse.getData() == null || statsResponse.getData().isEmpty()) {
            return ProblemDetailStatistics.empty(problemId);
        }

        StatisticsResponse stats = statsResponse.getData().getFirst();


        // 2. 사용자의 마지막 제출 시간 조회 (필요한 경우)
        LocalDateTime lastSubmittedAt = null;
        if (userId != null) {
            ApiResponse<SubmissionListResponse> submissionResponse = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/submissions/{problemId}")
                            .queryParam("userId", userId)
                            .build(problemId))
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<ApiResponse<SubmissionListResponse>>() {})
                    .timeout(TIMEOUT)
                    .block();

            if (submissionResponse != null
                    && submissionResponse.getData() != null
                    && !CollectionUtils.isEmpty(submissionResponse.getData().submissions())) {
                lastSubmittedAt = submissionResponse.getData().submissions().stream()
                        .max(Comparator.comparing(SubmissionListResponse.SubmissionInfo::createdAt))
                        .map(SubmissionListResponse.SubmissionInfo::createdAt)
                        .orElse(null);
            }
        }
        // 3. submitStatus 결정
        String submitStatus;
        if (stats.passed() == null) {
            submitStatus = "UNSOLVED";
        } else if (stats.passed()) {
            submitStatus = "PASS";
        } else {

            submitStatus = "FAIL";
        }

        return new ProblemDetailStatistics(
                problemId,
                submitStatus,
                stats.totalSubmissions(),
                stats.passedSubmissions(),
                stats.passRate(),
                lastSubmittedAt
        );

    }


    /**
     * 문제별 통계 + 사용자 최신 제출 요약 조회
     *
     * @param problemIds      목록에 표시할 문제 번호
     * @param userId          현재 사용자(없으면 통계만 내려줌)
     * @return 문제번호 → 요약 정보
     */
    public Map<Long, ProblemSummary> fetchProblemSummaries(List<Long> problemIds, Long userId) {
        if (CollectionUtils.isEmpty(problemIds)) {
            return Collections.emptyMap();
        }

        Map<Long, ProblemStatisticsResponse> stats = fetchStatistics(problemIds, userId);
        Map<Long, SubmissionListResponse.SubmissionInfo> latest = userId == null
                ? Collections.emptyMap()
                : fetchLatestUserSubmissions(problemIds, userId);

        Map<Long, ProblemSummary> result = new HashMap<>();

        for (Long problemId : problemIds) {
            ProblemStatisticsResponse stat = stats.getOrDefault(
                    problemId,
                    ProblemStatisticsResponse.empty(problemId)
            );

            SubmissionListResponse.SubmissionInfo info = latest.get(problemId);

            result.put(problemId, new ProblemSummary(
                    problemId,
                    stat.totalSubmissions(),
                    stat.passedSubmissions(),
                    stat.passRate(),
                    info != null ? info.evaluationResult() : null,
                    info != null ? info.createdAt() : null
            ));
        }

        return result;
    }

    private Map<Long, ProblemStatisticsResponse> fetchStatistics(List<Long> problemIds, Long userId) {
        ApiResponse<List<ProblemStatisticsResponse>> response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/v1/submissions/statistics")
                        .queryParam("problemIds", problemIds)
                        .queryParam("userId",userId)
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<ApiResponse<List<ProblemStatisticsResponse>>>() {})
                .timeout(TIMEOUT)
                .block();

        if (response == null || response.getData() == null) {
            return Collections.emptyMap();
        }

        return response.getData().stream()
                .collect(Collectors.toMap(
                        ProblemStatisticsResponse::problemId,
                        stat -> stat
                ));
    }



    private Map<Long, SubmissionListResponse.SubmissionInfo> fetchLatestUserSubmissions(List<Long> problemIds, Long userId) {
        Map<Long, SubmissionListResponse.SubmissionInfo> result = new HashMap<>();

        for (Long problemId : problemIds) {
            ApiResponse<SubmissionListResponse> response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/submissions/{problemId}")
                            .queryParam("userId", userId)
                            .build(problemId))
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<ApiResponse<SubmissionListResponse>>() {})
                    .timeout(TIMEOUT)
                    .block();

            if (response == null || response.getData() == null || CollectionUtils.isEmpty(response.getData().submissions())) {
                continue;
            }

            SubmissionListResponse.SubmissionInfo latest = response.getData().submissions().stream()
                    .max(Comparator.comparing(SubmissionListResponse.SubmissionInfo::createdAt))
                    .orElse(null);

            if (latest != null) {
                result.put(problemId, latest);
            }
        }

        return result;
    }


}