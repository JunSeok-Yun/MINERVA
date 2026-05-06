package com.dumva.gateway.config;

import com.dumva.gateway.filter.GlobalIdConvertFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.factory.rewrite.ModifyRequestBodyGatewayFilterFactory;
import org.springframework.cloud.gateway.filter.factory.rewrite.ModifyResponseBodyGatewayFilterFactory;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RoutingConfig {
    @Value("${backend.base.url.user-service}")
    private String userServiceBaseUrl;
    @Value("${backend.base.url.problem-service}")
    private String problemServiceBaseUrl;
    @Value("${backend.base.url.submission-evaluation-service}")
    private String submissionEvaluationServiceBaseUrl;
    @Value("${backend.base.url.exam-service}")
    private String examServiceBaseUrl;
    @Value("${backend.base.url.exam-submission-evaluation-service}")
    private String examSubmissionEvaluationServiceBaseUrl;


    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder,
                                           ModifyRequestBodyGatewayFilterFactory modifyRequestBody,
                                           ModifyResponseBodyGatewayFilterFactory modifyResponseBody,
                                           GlobalIdConvertFilter globalIdConvertFilter) {
        return builder.routes()
                .route("user-service", r -> r.path("/api/v1/users/**", "/api/v1/user/**", "/api/v1/auth/**")
                        .filters(f -> globalIdConvertFilter.setIdConversionFilters(f, modifyRequestBody, modifyResponseBody))
                        .uri(userServiceBaseUrl))
                .route("problem-service", r -> r.path("/api/v1/problems/**")
                        .filters(f -> globalIdConvertFilter.setIdConversionFilters(f, modifyRequestBody, modifyResponseBody))
                        .uri(problemServiceBaseUrl))
                .route("submission-evaluation-service", r -> r.path("/api/v1/submissions/**", "/api/v1/evaluations/**")
                        .filters(f -> globalIdConvertFilter.setIdConversionFilters(f, modifyRequestBody, modifyResponseBody))
                        .uri(submissionEvaluationServiceBaseUrl))
                .route("exam-service", r -> r.path("/api/v1/exams/**")
                        .filters(f -> globalIdConvertFilter.setIdConversionFilters(f, modifyRequestBody, modifyResponseBody))
                        .uri(examServiceBaseUrl))
                .route("exam-submission-evaluation-service", r -> r.path("/api/v1/exam-submissions/**", "/api/v1/grading/**", "/api/v1/exam-results/**")
                        .filters(f -> globalIdConvertFilter.setIdConversionFilters(f, modifyRequestBody, modifyResponseBody))
                        .uri(examSubmissionEvaluationServiceBaseUrl))
                //TODO: exam-submission-evaluation-service route 경로 추가

                .route("user-service-swagger", r -> r.path("/v3/api-docs/users")
                        .filters(f -> f.rewritePath("/v3/api-docs/users", "/v3/api-docs"))
                        .uri(userServiceBaseUrl))
                .route("submission-evaluation-service-swagger", r -> r.path("/v3/api-docs/submissions")
                        .filters(f -> f.rewritePath("/v3/api-docs/submissions", "/v3/api-docs"))
                        .uri(submissionEvaluationServiceBaseUrl))
                .route("problem-service-swagger", r -> r.path("/v3/api-docs/problems")
                        .filters(f -> f.rewritePath("/v3/api-docs/problems", "/v3/api-docs"))
                        .uri(problemServiceBaseUrl))
                .route("exam-service-swagger", r -> r.path("/v3/api-docs/exams")
                        .filters(f -> f.rewritePath("/v3/api-docs/exams", "/v3/api-docs"))
                        .uri(examServiceBaseUrl))
                .route("exam-submission-evaluation-swagger", r -> r.path("/v3/api-docs/exam-submission-evaluation")
                        .filters(f -> f.rewritePath("/v3/api-docs/exam-submission-evaluation", "/v3/api-docs"))
                        .uri(examSubmissionEvaluationServiceBaseUrl))
                //TODO: exam-submission-evaluation-service swagger 경로 추가
                .build();
    }
}