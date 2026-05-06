package com.dumva.gateway.filter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.LongNode;
import com.fasterxml.jackson.databind.node.TextNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.factory.rewrite.ModifyRequestBodyGatewayFilterFactory;
import org.springframework.cloud.gateway.filter.factory.rewrite.ModifyResponseBodyGatewayFilterFactory;
import org.springframework.cloud.gateway.route.builder.GatewayFilterSpec;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
public class GlobalIdConvertFilter{
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final List<HttpMethod> BODY_METHODS = List.of(HttpMethod.POST, HttpMethod.PUT, HttpMethod.PATCH);

    /**
     * ------------------------------------------------------------------
     *   📌 공통 "ID 변환 필터 세트" — 여러 route에서 재사용 가능
     * ------------------------------------------------------------------
     */
    public GatewayFilterSpec setIdConversionFilters(
            GatewayFilterSpec f,
            ModifyRequestBodyGatewayFilterFactory modifyRequestBody,
            ModifyResponseBodyGatewayFilterFactory modifyResponseBody) {

        // 1) 요청 바디 변환 (String JSON → String JSON)
        f.modifyRequestBody(String.class, String.class, MediaType.APPLICATION_JSON_VALUE,
                (exchange, originalBody) -> {
                    if (originalBody == null || originalBody.isBlank()) {
                        return Mono.just(originalBody == null ? "" : originalBody);
                    }
                    try {
                        JsonNode root = objectMapper.readTree(originalBody);
                        convertIdFields(root, true); // Request: String -> Long
                        return Mono.just(objectMapper.writeValueAsString(root));
                    } catch (Exception e) {
                        log.warn("[ModifyRequestBody] 변환 실패, 원본 유지: {}", e.getMessage());
                        return Mono.just(originalBody);
                    }
                });

        // 2) 헤더 및 쿼리 파라미터 변환
        f.filter((exchange, chain) -> {
            ServerHttpRequest req = exchange.getRequest();

            // 2-1) 헤더
            HttpHeaders newHeaders = new HttpHeaders();
            newHeaders.putAll(req.getHeaders());

            req.getHeaders().forEach((name, values) -> {
                if (isIdField(name)) {
                    List<String> replaced = values.stream()
                            .map(this::convertStringToLongString)
                            .collect(Collectors.toList());
                    newHeaders.put(name, replaced);
                }
            });

            // 2-2) QueryParam
            URI origUri = req.getURI();
            UriComponentsBuilder builder = UriComponentsBuilder.fromUri(origUri);

            MultiValueMap<String, String> params = req.getQueryParams();
            params.forEach((key, values) -> {
                if (isIdField(key)) {
                    List<String> newVals = values.stream()
                            .map(this::convertStringToLongString)
                            .collect(Collectors.toList());
                    builder.replaceQueryParam(key, newVals.toArray());
                }
            });

            URI newUri = builder.build().toUri();

            ServerHttpRequest mutated = req.mutate()
                    .uri(newUri)
                    .headers(h -> h.putAll(newHeaders))
                    .build();

            return chain.filter(exchange.mutate().request(mutated).build());
        });

        // 3) 응답 바디 변환 (Long -> String)
        f.modifyResponseBody(String.class, String.class, MediaType.APPLICATION_JSON_VALUE,
                (exchange, originalBody) -> {
                    if (originalBody == null || originalBody.isBlank()) {
                        return Mono.just(originalBody == null ? "" : originalBody);
                    }
                    try {
                        JsonNode root = objectMapper.readTree(originalBody);
                        convertIdFields(root, false); // Response: Long -> String
                        return Mono.just(objectMapper.writeValueAsString(root));
                    } catch (Exception e) {
                        log.warn("[ModifyResponseBody] 변환 실패, 원본 유지: {}", e.getMessage());
                        return Mono.just(originalBody);
                    }
                });

        return f; // ⚠ 필수: GatewayFilterSpec 반환
    }

    private boolean isIdField(String key) {
        if (key == null) return false;
        String lower = key.toLowerCase();
        return lower.endsWith("id");
    }

    private String convertStringToLongString(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        if (trimmed.matches("\\d+")) {
            try {
                return String.valueOf(Long.parseLong(trimmed));
            } catch (Exception ignored) {}
        }
        return value;
    }

    private void convertIdFields(JsonNode node, boolean requestMode) {
        if (node == null || node.isNull()) return;

        if (node.isObject()) {
            node.fields().forEachRemaining(entry -> {
                String key = entry.getKey();
                JsonNode value = entry.getValue();

                if (isIdField(key)) {
                    try {
                        if (requestMode && value.isTextual()) { // "string" → long
                            String t = value.asText();
                            if (t.matches("\\d+")) {
                                ((com.fasterxml.jackson.databind.node.ObjectNode) node)
                                        .set(key, new LongNode(Long.parseLong(t)));
                            }
                        } else if (!requestMode && value.isIntegralNumber()) { // long → "string"
                            ((com.fasterxml.jackson.databind.node.ObjectNode) node)
                                    .set(key, new TextNode(String.valueOf(value.asLong())));
                        }
                    } catch (Exception ignored) {}
                }

                if (value.isContainerNode()) convertIdFields(value, requestMode);
            });
        }
        else if (node.isArray()) {
            node.forEach(item -> convertIdFields(item, requestMode));
        }
    }

}
