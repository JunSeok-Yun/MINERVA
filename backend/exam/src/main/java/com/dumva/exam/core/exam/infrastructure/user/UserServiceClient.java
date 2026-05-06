package com.dumva.exam.core.exam.infrastructure.user;

import com.dumva.exam.core.exam.infrastructure.user.dto.CandidateData;
import com.dumva.exam.core.exam.infrastructure.user.dto.CandidateResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Slf4j
@Component
public class UserServiceClient {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private final WebClient webClient;

    public UserServiceClient(
            @Qualifier("userWebClient") WebClient webClient
    ) {
        this.webClient = webClient;
    }

    public int getCandidateCount(Long examId) {

        log.info("User 서비스 호출 시작 - examId: {}", examId);

        try {
            CandidateResponse response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/user/candidates")
                            .queryParam("examId", examId)
                            .build())
                    .retrieve()
                    .bodyToMono(CandidateResponse.class)
                    .onErrorResume(e -> {
                        log.error("User 서비스 호출 실패 - examId: {}, error: {}", examId, e.getMessage(), e);
                        return Mono.just(new CandidateResponse(200, "", new CandidateData(java.util.Collections.emptyList())));
                    })
                    .timeout(TIMEOUT)
                    .block();

            return response != null ? response.getTotalCandidates() : 0;
        }catch (Exception e) {
            return 0;
        }
    }

}
