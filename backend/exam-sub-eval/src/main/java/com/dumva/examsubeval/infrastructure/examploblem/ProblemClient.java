package com.dumva.examsubeval.infrastructure.examploblem;

import com.dumva.examsubeval.global.RestTemplateHelper;
import com.dumva.examsubeval.infrastructure.examploblem.response.AssignmentExamProblem;
import com.dumva.examsubeval.infrastructure.examploblem.response.DebugExamProblem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProblemClient {
    private final RestTemplateHelper restTemplateHelper;

    @Value("${problem.api.url}")
    private String problemBaseUrl;

    public DebugExamProblem getDebugProblem(Long problemId) {
        String url = problemBaseUrl + "/api/v1/exams/"+problemId+"/solutions/debugging";
        DebugExamProblem response = restTemplateHelper.get(url, DebugExamProblem.class);
        log.info("[PROBLEM CLIENT]: {}", response);
        return response;
//        return mockDebugProblem(problemId);
    }

    private DebugExamProblem mockDebugProblem(Long problemId) {
            return new DebugExamProblem(
                    problemId,
                    "java",
                    10,
                    100,
                    List.of(
                    new DebugExamProblem.ExecutionData("1 1", "2", false),
                    new DebugExamProblem.ExecutionData("1 2", "3", false),
                    new DebugExamProblem.ExecutionData("1 3", "4", false),
                    new DebugExamProblem.ExecutionData("1 4", "5", true),
                    new DebugExamProblem.ExecutionData("1 5", "5", true)
            ));
    }

    public AssignmentExamProblem getAssignmentProblem(Long problemId) {
        String url = problemBaseUrl + "/api/v1/exams/"+problemId+"/solutions/assignment";
        AssignmentExamProblem response = restTemplateHelper.get(url, AssignmentExamProblem.class);
        log.info("[PROBLEM CLIENT]: {}", response);
        return response;
//        return mockAssignmentProblem(problemId);
    }

    private AssignmentExamProblem mockAssignmentProblem(Long problemId) {
            return new AssignmentExamProblem(
                    problemId,
                    "spring",
                    List.of(
                            new AssignmentExamProblem.FileEntry("test/settings.gradle", "rootProject.name = 'test'\n"),
                            new AssignmentExamProblem.FileEntry("test/build.gradle", "plugins {\n\tid 'java'\n\tid 'org.springframework.boot' version '3.5.7'\n\tid 'io.spring.dependency-management' version '1.1.7'\n}\n\ngroup = 'com.example'\nversion = '0.0.1-SNAPSHOT'\ndescription = 'Demo project for Spring Boot'\n\njava {\n\ttoolchain {\n\t\tlanguageVersion = JavaLanguageVersion.of(17)\n\t}\n}\n\nrepositories {\n\tmavenCentral()\n}\n\ndependencies {\n\timplementation 'org.springframework.boot:spring-boot-starter'\n\ttestImplementation 'org.springframework.boot:spring-boot-starter-test'\n\ttestRuntimeOnly 'org.junit.platform:junit-platform-launcher'\n}\n\ntasks.named('test') {\n\tuseJUnitPlatform()\n}\n"),
                            new AssignmentExamProblem.FileEntry("test/src/test/java/com/example/test/TestApplicationTests.java", "package com.example.test;\n\nimport org.junit.jupiter.api.Test;\nimport org.springframework.boot.test.context.SpringBootTest;\n\n@SpringBootTest\nclass TestApplicationTests {\n\n\t@Test\n\tvoid contextLoads() {\n\t}\n\n}\n"),
                            new AssignmentExamProblem.FileEntry("test/src/test/java/com/example/test/CalculatorTest.java", "package com.example.test;\n\nimport org.junit.jupiter.api.DisplayName;\nimport org.junit.jupiter.api.Test;\n\nimport static org.junit.jupiter.api.Assertions.assertEquals;\nimport static org.junit.jupiter.api.Assertions.assertThrows;\n\npublic class CalculatorTest {\n    private final Calculator calculator = new Calculator();\n\n    @Test\n    @DisplayName(\\\"더하기 테스트\\\")\n    void testAdd() {\n        assertEquals(5, calculator.add(2, 3));\n    }\n\n    @Test\n    @DisplayName(\\\"빼기 테스트\\\")\n    void testSubtract() {\n        assertEquals(1, calculator.subtract(3, 2));\n    }\n\n    @Test\n    @DisplayName(\\\"곱하기 테스트\\\")\n    void testMultiply() {\n        assertEquals(6, calculator.multiply(2, 3));\n    }\n\n    @Test\n    @DisplayName(\\\"나누기 테스트\\\")\n    void testDivide() {\n        assertEquals(2.5, calculator.divide(5, 2));\n    }\n\n   }\n"),
                            new AssignmentExamProblem.FileEntry("test/src/main/resources/application.properties", "spring.application.name=test\n"),
                            new AssignmentExamProblem.FileEntry("test/src/main/java/com/example/test/TestApplication.java", "package com.example.test;\n\nimport org.springframework.boot.SpringApplication;\nimport org.springframework.boot.autoconfigure.SpringBootApplication;\n\n@SpringBootApplication\npublic class TestApplication {\n\n\tpublic static void main(String[] args) {\n\t\tSpringApplication.run(TestApplication.class, args);\n\t}\n\n}\n"),
                            new AssignmentExamProblem.FileEntry("test/src/main/java/com/example/test/Calculator.java", "package com.example.test;\n\nimport org.springframework.stereotype.Service;\n\n@Service\npublic class Calculator {\n\n    public int add(int a, int b) {\n        return 0;\n    }\n\n    public int subtract(int a, int b) {\n        return 0;\n    }\n\n    public int multiply(int a, int b) {\n        return 0;\n    }\n\n    public double divide(int a, int b) {\n        if (b == 0) throw new IllegalArgumentException(\\\"0으로 나눌 수 없습니다.\\\");\n        return 0;\n    }\n}\n")
                    )
            );
    }
}
