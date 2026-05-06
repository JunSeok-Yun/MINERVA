package com.dumva.examsubeval.infrastructure.executor;

import com.dumva.common.exception.DumvaException;
import com.dumva.examsubeval.global.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ExecutorFactory {
    private final GradleExecutor gradleExecutor;
    private final JavaExecutor javaExecutor;

    public <T> BaseExecutor<T> getExecutor(String languageType, Class<T> type) {
        BaseExecutor<?> executor = switch (languageType.toLowerCase()) {
            case "spring" -> gradleExecutor;
            case "java" -> javaExecutor;
            default -> throw new DumvaException(ErrorCode.UNAVAILABLE_RUNTIME, "제공하지 않는 런타임 환경: " + languageType);
        };
        return executor.forType(type); // 타입 체크 후 안전하게 반환
    }
}
