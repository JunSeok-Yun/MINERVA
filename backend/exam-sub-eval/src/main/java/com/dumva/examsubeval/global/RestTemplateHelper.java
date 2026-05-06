package com.dumva.examsubeval.global;

import com.dumva.common.exception.DumvaException;
import com.dumva.common.response.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;


@Component
@RequiredArgsConstructor
public class RestTemplateHelper {
    private final RestTemplate restTemplate;

    public <T> T get(String url, Class<T> responseType) {
        ResponseEntity<ApiResponse<Map<String, Object>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponse<Map<String, Object>>>() {}
        );

        ApiResponse<Map<String, Object>> body = response.getBody();
        if (body == null) {
            throw new DumvaException(ErrorCode.EXTERNAL_EXCEPTION);
        }
        if (body.getStatus() / 100 != 2) {
            throw new DumvaException(ErrorCode.EXTERNAL_EXCEPTION, body.getMessage());
        }

        // LinkedHashMap → 실제 타입으로 변환
        ObjectMapper mapper = new ObjectMapper();
        return mapper.convertValue(body.getData(), responseType);
    }

    // 제네릭 타입을 유지
    private <T> ParameterizedTypeReference<ApiResponse<T>> buildType(Class<T> type) {
        return new ParameterizedTypeReference<>() {};
    }
}