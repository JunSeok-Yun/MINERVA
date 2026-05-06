package com.dumva.submissionevaluation;

import org.springframework.boot.SpringApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
@ComponentScan(basePackages = {
		"com.dumva.submissionevaluation",
		"com.dumva.common"  // 공통 예외 핸들러 패키지 추가
})
public class SubmissionEvaluationApplication {

	public static void main(String[] args) {
		SpringApplication.run(SubmissionEvaluationApplication.class, args);
	}

}
