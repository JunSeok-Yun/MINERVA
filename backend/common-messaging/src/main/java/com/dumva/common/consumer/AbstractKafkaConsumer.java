package com.dumva.common.consumer;

/**
 * kafka 메시지 컨슈머를 구현하기 위한 추상 클래스입니다.
 *
 * <p>이 클래스를 상속하는 모든 Consumer는 반드시
 * {@link org.springframework.kafka.annotation.KafkaListener} Annotation을
 * 클래스나 메서드에 직접 선언해야 합니다.</p>
 *
 <pre>
 * 예시:
 * {@code
 * @Component
 * @KafkaListener(topics = KafkaTopics.PROBLEM_CREATED, groupId = "submission-eval-problem")
 * public class ProblemCreatedConsumer extends AbstractKafkaConsumer<DomainEvent<ProblemDto>> {
 *     @Override
 *     public void handleMessage(DomainEvent<ProblemDto> event) {
 *         ...
 *     }
 * }
 * }
 * </pre>
 * @param <T> 수신할 메세지 타입
 */

public abstract class AbstractKafkaConsumer<T> {
    protected abstract void handleMessage(T message);
}

