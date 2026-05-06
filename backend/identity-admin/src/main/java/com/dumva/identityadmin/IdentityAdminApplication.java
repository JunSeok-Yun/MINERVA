package com.dumva.identityadmin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
@ComponentScan(basePackages = {
		"com.dumva.identityadmin",
		"com.dumva.common"  // 공통 예외 핸들러 패키지 추가
})
public class IdentityAdminApplication {

	public static void main(String[] args) {
		SpringApplication.run(IdentityAdminApplication.class, args);
	}

}
