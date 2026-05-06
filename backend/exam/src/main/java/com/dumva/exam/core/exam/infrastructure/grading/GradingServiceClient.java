package com.dumva.exam.core.exam.infrastructure.grading;

import com.dumva.exam.core.exam.infrastructure.grading.dto.GradingInitializationRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Component
public class GradingServiceClient {

    private final WebClient webClient;

    public GradingServiceClient(
            @Qualifier("gradingWebClient") WebClient webClient
    ) {
        this.webClient = webClient;
    }

    /**
     * 채점 초기화 API 호출
     */
    public void initializeGrading(GradingInitializationRequest request) {

        log.info("채점 초기화 요청 시작 - examId: {}", request.examId());
        try {
            webClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/grading/initialization")
                            .build()
                    )
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();

            log.info("채점 초기화 요청 성공: examId={}", request.examId());
        } catch (Exception e) {
            log.error("채점 초기화 요청 실패: examId={}, error={}",
                    request.examId(), e.getMessage(), e);
            // 실패해도 스케줄러는 계속 진행 (다음 번에 재시도)
        }
    }
}
