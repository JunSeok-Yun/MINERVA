package com.dumva.submissionevaluation.infrastructure.problem;

import com.dumva.common.exception.DumvaException;
import com.dumva.common.response.ApiResponse;
import com.dumva.submissionevaluation.application.dto.assignment.*;
import com.dumva.submissionevaluation.application.dto.codereview.*;
import com.dumva.submissionevaluation.application.dto.intent.*;
import com.dumva.submissionevaluation.global.ErrorCode;
import com.dumva.submissionevaluation.infrastructure.problem.dto.AssignmentSolutionResponse;
import com.dumva.submissionevaluation.infrastructure.problem.dto.CodeReviewSolutionResponse;
import com.dumva.submissionevaluation.infrastructure.problem.dto.DebugSolutionResponse;
import com.dumva.submissionevaluation.infrastructure.problem.dto.IntentSolutionResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

/**
 * Problem 서비스와의 통신을 담당하는 클라이언트
 * TODO:
 *  - SUGGESTION 1. 서비스 간 통신에는 ApiResponse를 굳이 사용하지 않아도 될 것 같다는 생각이 듭니다.
 *      (status, message 문자열을 굳이 파싱하지 않아 불필요해 보이고, ApiResponse는 프론트 전용 포맷이므로 응답 포맷이 바뀌면 내부 로직을 수정하게 될 수도 있는 구조인 것 같습니다.)
 *  - SUGGESTION 2. DTO converting은 해당 DTO 클래스 내부에서 담당하는 것이 객체지향적인것 같습니다.
 *  - SUGGESTION 3. WebClient 기본 사용법에 대해 중복 코드가 많습니다. 또, webclient 객체는 thread safe 하기 때문에 매번 객체를 생성해서 사용할 필요가 없을 것 같습니다.
 *  - SUGGESTION 4. infrastructure 계층에서 사용되는 DTO 이름도 command 여서 헷갈릴 여지가 있습니다.
 */
@Component
@Slf4j
public class ProblemClient {
    private final WebClient webClient;
    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    public ProblemClient(
            WebClient.Builder webClientBuilder,
            @Value("${problem.api.url}") String problemApiUrl
    ) {
        this.webClient = webClientBuilder
                .baseUrl(problemApiUrl)
                .build();
    }

    /**
     * 코드 리뷰 문제의 모범 답안 정보 조회
     *
     * @param problemId 문제 ID
     * @return CodeReviewSolutionCommand
     */
    public CodeReviewSolutionCommand getCodeReviewSolution(Long problemId) {
        log.info("[ProblemClient] Fetching code review Solution for problemId: {}", problemId);

        try {
            ApiResponse<CodeReviewSolutionResponse> apiResponse = webClient.get()
                    .uri("/api/v1/problems/code-review/{problemId}", problemId)
                    .retrieve()
                    .onStatus(
                            status -> status.is4xxClientError() || status.is5xxServerError(),
                            clientResponse -> {
                                log.error("[ProblemClient] Failed to fetch code review Solution. Status: {}", clientResponse.statusCode());
                                return Mono.error(new DumvaException(ErrorCode.PROBLEM_SERVICE_UNAVAILABLE));
                            }
                    )
                    .bodyToMono(new ParameterizedTypeReference<ApiResponse<CodeReviewSolutionResponse>>() {})
                    .timeout(TIMEOUT)
                    .block();

            if (apiResponse == null || apiResponse.getData() == null) {
                log.error("[ProblemClient] Response is null for problemId: {}", problemId);
                throw new DumvaException(ErrorCode.PROBLEM_NOT_FOUND);
            }

            return convertToCodeReviewSolutionCommand(apiResponse.getData());

        } catch (Exception e) {
            log.error("[ProblemClient] Error fetching code review Solution for problemId: {}", problemId, e);
            if (e instanceof DumvaException) {
                throw e;
            }
            throw new DumvaException(ErrorCode.PROBLEM_SERVICE_UNAVAILABLE);
        }
    }

    /**
     * CodeReviewSolutionResponse를 CodeReviewSolutionCommand로 변환
     */
    private CodeReviewSolutionCommand convertToCodeReviewSolutionCommand(CodeReviewSolutionResponse response) {
        List<CodeReviewSolutionCommand.CodeReviewSolution> solutions = response.codeReviewSolutions().stream()
                .map(codeReviewSolution -> CodeReviewSolutionCommand.CodeReviewSolution.of(
                        codeReviewSolution.questionNumber(),
                        codeReviewSolution.startLine(),
                        codeReviewSolution.endLine(),
                        codeReviewSolution.comment(),
                        codeReviewSolution.isCore()
                ))
                .toList();

        return CodeReviewSolutionCommand.of(response.passThreshold(), solutions);
    }


    /**
     * 의도 파악 문제의 가이드 정보 조회
     *
     * @param problemId 문제 ID
     * @return IntentSolutionCommand
     */
    public IntentSolutionCommand getIntentSolution(Long problemId) {
        log.info("[ProblemClient] Fetching intent Solution for problemId: {}", problemId);

        try {
            ApiResponse<IntentSolutionResponse> apiResponse = webClient.get()
                    .uri("/api/v1/problems/intent/{problemId}", problemId)
                    .retrieve()
                    .onStatus(
                            status -> status.is4xxClientError() || status.is5xxServerError(),
                            clientResponse -> {
                                log.error("[ProblemClient] Failed to fetch intent Solution. Status: {}", clientResponse.statusCode());
                                return Mono.error(new DumvaException(ErrorCode.PROBLEM_SERVICE_UNAVAILABLE));
                            }
                    )
                    .bodyToMono(new ParameterizedTypeReference<ApiResponse<IntentSolutionResponse>>() {})
                    .timeout(TIMEOUT)
                    .block();

            if (apiResponse == null || apiResponse.getData() == null) {
                log.error("[ProblemClient] Response is null for problemId: {}", problemId);
                throw new DumvaException(ErrorCode.PROBLEM_NOT_FOUND);
            }

            return convertToIntentSolutionCommand(apiResponse.getData());

        } catch (Exception e) {
            log.error("[ProblemClient] Error fetching intent Solution for problemId: {}", problemId, e);
            if (e instanceof DumvaException) {
                throw e;
            }
            throw new DumvaException(ErrorCode.PROBLEM_SERVICE_UNAVAILABLE);
        }
    }

    /**
     * IntentSolutionResponse를 IntentSolutionCommand로 변환
     */
    private IntentSolutionCommand convertToIntentSolutionCommand(IntentSolutionResponse response) {
        List<IntentSolutionCommand.IntentSolution> solutions = response.intentSolutions().stream()
                .map(intentSolution -> IntentSolutionCommand.IntentSolution.of(
                        intentSolution.questionNumber(),
                        intentSolution.answer()
                ))
                .toList();

        return IntentSolutionCommand.of(solutions);
    }

    /**
     * 과제 테스트 문제의 모범 답안 정보 조회
     *
     * @param problemId 문제 ID
     * @return AssignmentSolutionCommand
     */
    public AssignmentSolutionResponse getAssignmentSolution(Long problemId) {
        log.info("[ProblemClient] Fetching assignment Solution for problemId: {}", problemId);

        try {
            ApiResponse<AssignmentSolutionResponse> apiResponse = webClient.get()
                    .uri("/api/v1/problems/assignment/{problemId}", problemId)
                    .retrieve()
                    .onStatus(
                            status -> status.is4xxClientError() || status.is5xxServerError(),
                            clientResponse -> {
                                log.error("[ProblemClient] Failed to fetch assignment Solution. Status: {}", clientResponse.statusCode());
                                return Mono.error(new DumvaException(ErrorCode.PROBLEM_SERVICE_UNAVAILABLE));
                            }
                    )
                    .bodyToMono(new ParameterizedTypeReference<ApiResponse<AssignmentSolutionResponse>>() {})
                    .timeout(TIMEOUT)
                    .block();

            if (apiResponse == null || apiResponse.getData() == null) {
                log.error("[ProblemClient] Response is null for problemId: {}", problemId);
                throw new DumvaException(ErrorCode.PROBLEM_NOT_FOUND);
            }

            return apiResponse.getData();
//            return new AssignmentSolutionResponse(
//                    problemId,
//                    "spring",
//                    List.of(
//                            new AssignmentSolutionResponse.FileEntry("test/settings.gradle", "rootProject.name = 'test'\n"),
//                            new AssignmentSolutionResponse.FileEntry("test/HELP.md", "# Getting Started\n\n### Reference Documentation\nFor further reference, please consider the following sections:\n\n* [Official Gradle documentation](https://docs.gradle.org)\n* [Spring Boot Gradle Plugin Reference Guide](https://docs.spring.io/spring-boot/3.5.7/gradle-plugin)\n* [Create an OCI image](https://docs.spring.io/spring-boot/3.5.7/gradle-plugin/packaging-oci-image.html)\n\n### Additional Links\nThese additional references should also help you:\n\n* [Gradle Build Scans – insights for your project's build](https://scans.gradle.com#gradle)\n\n"),
//                            new AssignmentSolutionResponse.FileEntry("test/build.gradle", "plugins {\n\tid 'java'\n\tid 'org.springframework.boot' version '3.5.7'\n\tid 'io.spring.dependency-management' version '1.1.7'\n}\n\ngroup = 'com.example'\nversion = '0.0.1-SNAPSHOT'\ndescription = 'Demo project for Spring Boot'\n\njava {\n\ttoolchain {\n\t\tlanguageVersion = JavaLanguageVersion.of(17)\n\t}\n}\n\nrepositories {\n\tmavenCentral()\n}\n\ndependencies {\n\timplementation 'org.springframework.boot:spring-boot-starter'\n\ttestImplementation 'org.springframework.boot:spring-boot-starter-test'\n\ttestRuntimeOnly 'org.junit.platform:junit-platform-launcher'\n}\n\ntasks.named('test') {\n\tuseJUnitPlatform()\n}\n"),
//                            new AssignmentSolutionResponse.FileEntry("test/.gitignore", "HELP.md\n.gradle\nbuild/\n!gradle/wrapper/gradle-wrapper.jar\n!**/src/main/**/build/\n!**/src/test/**/build/\n\n### STS ###\n.apt_generated\n.classpath\n.factorypath\n.project\n.settings\n.springBeans\n.sts4-cache\nbin/\n!**/src/main/**/bin/\n!**/src/test/**/bin/\n\n### IntelliJ IDEA ###\n.idea\n*.iws\n*.iml\n*.ipr\nout/\n!**/src/main/**/out/\n!**/src/test/**/out/\n\n### NetBeans ###\n/nbproject/private/\n/nbbuild/\n/dist/\n/nbdist/\n/.nb-gradle/\n\n### VS Code ###\n.vscode/\n"),
//                            new AssignmentSolutionResponse.FileEntry("test/.gitattributes", "/gradlew text eol=lf\n*.bat text eol=crlf\n*.jar binary\n"),
//                            new AssignmentSolutionResponse.FileEntry("test/gradlew.bat", "@rem\n@rem Copyright 2015 the original author or authors.\n@rem\n@rem Licensed under the Apache License, Version 2.0 ..."),
//                            new AssignmentSolutionResponse.FileEntry("test/gradlew", "#!/bin/sh\n\n# Copyright © 2015-2021 the original authors ..."),
//                            new AssignmentSolutionResponse.FileEntry("test/src/test/java/com/example/test/TestApplicationTests.java", "package com.example.test;\n\nimport org.junit.jupiter.api.Test;\nimport org.springframework.boot.test.context.SpringBootTest;\n\n@SpringBootTest\nclass TestApplicationTests {\n\n\t@Test\n\tvoid contextLoads() {\n\t}\n\n}\n"),
//                            new AssignmentSolutionResponse.FileEntry("test/src/test/java/com/example/test/CalculatorTest.java", "package com.example.test;\n\nimport org.junit.jupiter.api.DisplayName;\nimport org.junit.jupiter.api.Test;\n\nimport static org.junit.jupiter.api.Assertions.assertEquals;\nimport static org.junit.jupiter.api.Assertions.assertThrows;\n\npublic class CalculatorTest {\n    private final Calculator calculator = new Calculator();\n\n    @Test\n    @DisplayName(\\\"더하기 테스트\\\")\n    void testAdd() {\n        assertEquals(5, calculator.add(2, 3));\n    }\n\n    @Test\n    @DisplayName(\\\"빼기 테스트\\\")\n    void testSubtract() {\n        assertEquals(1, calculator.subtract(3, 2));\n    }\n\n    @Test\n    @DisplayName(\\\"곱하기 테스트\\\")\n    void testMultiply() {\n        assertEquals(6, calculator.multiply(2, 3));\n    }\n\n    @Test\n    @DisplayName(\\\"나누기 테스트\\\")\n    void testDivide() {\n        assertEquals(2.5, calculator.divide(5, 2));\n    }\n\n   }\n"),
//                            new AssignmentSolutionResponse.FileEntry("test/src/main/resources/application.properties", "spring.application.name=test\n"),
//                            new AssignmentSolutionResponse.FileEntry("test/src/main/java/com/example/test/TestApplication.java", "package com.example.test;\n\nimport org.springframework.boot.SpringApplication;\nimport org.springframework.boot.autoconfigure.SpringBootApplication;\n\n@SpringBootApplication\npublic class TestApplication {\n\n\tpublic static void main(String[] args) {\n\t\tSpringApplication.run(TestApplication.class, args);\n\t}\n\n}\n"),
//                            new AssignmentSolutionResponse.FileEntry("test/src/main/java/com/example/test/Calculator.java", "package com.example.test;\n\nimport org.springframework.stereotype.Service;\n\n@Service\npublic class Calculator {\n\n    public int add(int a, int b) {\n        return 0;\n    }\n\n    public int subtract(int a, int b) {\n        return 0;\n    }\n\n    public int multiply(int a, int b) {\n        return 0;\n    }\n\n    public double divide(int a, int b) {\n        if (b == 0) throw new IllegalArgumentException(\\\"0으로 나눌 수 없습니다.\\\");\n        return 0;\n    }\n}\n")
//                    )
//            );

        } catch (Exception e) {
            log.error("[ProblemClient] Error fetching assignment Solution for problemId: {}", problemId, e);
            if (e instanceof DumvaException) {
                throw e;
            }
            throw new DumvaException(ErrorCode.PROBLEM_SERVICE_UNAVAILABLE);
        }
    }

    public DebugSolutionResponse getDebugSolution(Long problemId) {
        log.info("[ProblemClient] Fetching debug solution for problemId: {}", problemId);

        try {
            ApiResponse<DebugSolutionResponse> apiResponse = webClient.get()
                    .uri("/api/v1/problems/debugging/{problemId}", problemId)
                    .retrieve()
                    .onStatus(
                            status -> status.is4xxClientError() || status.is5xxServerError(),
                            clientResponse -> {
                                log.error("[ProblemClient] Failed to fetch debug Solution. Status: {}", clientResponse.statusCode());
                                return Mono.error(new DumvaException(ErrorCode.PROBLEM_SERVICE_UNAVAILABLE));
                            }
                    )
                    .bodyToMono(new ParameterizedTypeReference<ApiResponse<DebugSolutionResponse>>() {})
                    .timeout(TIMEOUT)
                    .block();

            if (apiResponse == null || apiResponse.getData() == null) {
                log.error("[ProblemClient] Response is null for problemId: {}", problemId);
                throw new DumvaException(ErrorCode.PROBLEM_NOT_FOUND);
            }
            return apiResponse.getData();
//            return new DebugSolutionResponse(
//                    problemId,
//                    "gradle",
//                    10,
//                    100,
//                    List.of(
//                    new DebugSolutionResponse.ExecutionData("1 1", "2", false),
//                    new DebugSolutionResponse.ExecutionData("1 2", "3", false),
//                    new DebugSolutionResponse.ExecutionData("1 3", "4", false),
//                    new DebugSolutionResponse.ExecutionData("1 4", "5", false),
//                    new DebugSolutionResponse.ExecutionData("1 5", "6", false)
//            ));
        } catch (Exception e) {
            log.error("[ProblemClient] Error fetching debug Solution for problemId: {}", problemId, e);
            if (e instanceof DumvaException) {
                throw e;
            }
            throw new DumvaException(ErrorCode.PROBLEM_SERVICE_UNAVAILABLE);
        }
    }
}
