package com.dumva.submissionevaluation.infrastructure.gms;

import com.dumva.common.exception.DumvaException;
import com.dumva.submissionevaluation.global.ErrorCode;
import com.dumva.submissionevaluation.infrastructure.gms.dto.GmsRequest;
import com.dumva.submissionevaluation.infrastructure.gms.dto.GmsResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.Exceptions;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Component
@Slf4j
public class GMSClient {
    private final WebClient client;
    private final String gmsModel;
    private final ObjectMapper objectMapper;

    public GMSClient(
            WebClient.Builder builder,
            @Value("${gms.api.key}") String key,
            @Value("${gms.api.url}") String url,
            @Value("${gms.api.model}") String model,
            ObjectMapper objectMapper
    ) {
        client = builder
                .baseUrl(url)
                .defaultHeader("Authorization", "Bearer " + key)
                .defaultHeader("Content-Type", "application/json")
                .build();
        this.gmsModel = model;
        this.objectMapper = objectMapper;
    }

    /**
     * 범용 LLM 호출 메서드
     *
     * @param prompt       LLM에게 전달할 프롬프트
     * @param responseType 응답을 파싱할 클래스 타입
     * @return CompletableFuture로 감싼 응답 객체
     */
    public <T> CompletableFuture<T> callLLM(String prompt, Class<T> responseType) {
        log.info("=== LLM Request Start ===");
        log.info("Generated Prompt:\n{}", prompt);

        GmsRequest req = new GmsRequest(gmsModel, List.of(
                Map.of("role", "developer", "content", "Answer in Korean"),
                Map.of("role", "user", "content", prompt)
        ));

        return client.post()
                .uri("")
                .bodyValue(req)
                .retrieve()
                .bodyToMono(GmsResponse.class)
                .doOnNext(res -> {
                    log.info("=== LLM Response Received ===");
                    log.info("Response: {}", res);
                    if (res.choices() != null && !res.choices().isEmpty()) {
                        String content = res.choices().getFirst().message().content();
                        log.info("LLM Raw Response Content:\n{}", content);
                    }
                })
                .map(res -> {
                    String content = res.choices().getFirst().message().content();
                    try {
                        T result = objectMapper.readValue(content, responseType);
                        if (result == null) {
                            log.error("Invalid response: result is null");
                            throw new DumvaException(ErrorCode.GMS_INVALID_RESPONSE);
                        }
                        log.info("Parsed Result: {}", result);
                        log.info("=== LLM Request End ===");
                        return result;
                    } catch (JsonProcessingException e) {
                        log.error("JSON parsing failed", e);
                        throw new DumvaException(ErrorCode.GMS_INVALID_RESPONSE_FORMAT);
                    }
                })
                .onErrorMap(Exceptions::isRetryExhausted,
                        ex -> new DumvaException(ErrorCode.GMS_SERVICE_UNAVAILABLE))
                .toFuture();
    }
}
