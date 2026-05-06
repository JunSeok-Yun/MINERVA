package com.dumva.message.core.email.infrastructure;


import com.dumva.common.consumer.AbstractKafkaConsumer;
import com.dumva.common.event.DomainEvent;
import com.dumva.message.core.email.application.EmailSendService;
import com.dumva.message.core.email.infrastructure.dto.CandidateDto;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SendMessageConsumer extends AbstractKafkaConsumer<DomainEvent<CandidateDto>> {
    private final EmailSendService emailSendService;

    @Override
    @KafkaListener(topics = "${kafka.topic.candidate-send-email-topic}", groupId = "email=service")
    protected void handleMessage(DomainEvent<CandidateDto> message) {
        CandidateDto payload = message.payload();

        emailSendService.sendCandidateCredentials(
                payload.email(),
                payload.name(),
                payload.candidateNo(),
                payload.password()
        );
    }
}
