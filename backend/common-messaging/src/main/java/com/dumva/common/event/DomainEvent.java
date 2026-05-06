package com.dumva.common.event;

import java.time.Instant;
import java.util.UUID;

/**
 * DomainEvent: 도메인 이벤트의 베이스 클래스
 * @param <T> payload 타입
 */
public record DomainEvent<T>(
        String type,
        T payload,
        MetaData metaData
) {
    public static <T> DomainEvent<T> creatEvent(String type,T payload, String source){
        return new DomainEvent<>(
                type,
                payload,
                new MetaData(
                        UUID.randomUUID().toString(),
                        source,
                        Instant.now()
                )
        );
    }

    public static record MetaData(
            String eventId,
            String source,
            Instant createdAt
    ) {}
}
