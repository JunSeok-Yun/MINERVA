package com.dumva.common.producer;

import com.dumva.common.event.DomainEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaProducer {
    private final KafkaTemplate<String, DomainEvent<?>> kafkaTemplate;

    public KafkaProducer(KafkaTemplate<String, DomainEvent<?>> kafkaTemplate){
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(String topic, DomainEvent<?> event) {
        kafkaTemplate.send(topic, event);
    }
}

