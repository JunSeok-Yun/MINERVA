package com.dumva.examsubeval.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Exam Submission & Evaluation API")
                        .description("시험 채점 및 평가 API 문서")
                        .version("v1.0.0"))
                .servers(List.of(
                        new Server().url("/").description("Default Server")
                ));
    }
}
