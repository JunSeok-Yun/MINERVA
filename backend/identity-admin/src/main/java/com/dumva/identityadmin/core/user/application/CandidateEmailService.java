package com.dumva.identityadmin.core.user.application;

import com.dumva.common.event.DomainEvent;
import com.dumva.common.producer.KafkaProducer;
import com.dumva.identityadmin.core.user.domain.entity.CandidateProfile;
import com.dumva.identityadmin.core.user.domain.entity.Users;
import com.dumva.identityadmin.core.user.domain.repository.CandidateProfileRepository;
import com.dumva.identityadmin.core.user.infrastructure.event.CandidatePayload;
import com.dumva.identityadmin.global.utils.PasswordGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CandidateEmailService {

    @Value("${kafka.topic.candidate-send-email-topic}")
    private String kafkaTopic;
    private final CandidateProfileRepository candidateProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordGenerator passwordGenerator;
    private final KafkaProducer kafkaProducer;

    @Transactional
    public void sendEmailsByExam(Long examId) {

        List<CandidateProfile> candidates =
                candidateProfileRepository.findAllByExamId(examId);

        for (CandidateProfile candidate : candidates) {
            sendOneCandidateEmail(candidate);  // 개별 트랜잭션
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void sendOneCandidateEmail(CandidateProfile candidate) {

        try {
            // 1) 임시 비밀번호 생성
            String rawPassword = passwordGenerator.generate();

            // 2) 유저 비밀번호 업데이트
            Users user = candidate.getUser();
            user.updatePassword(passwordEncoder.encode(rawPassword));

            kafkaProducer.publish(
                    kafkaTopic,
                    DomainEvent.creatEvent(
                            "email.candidate.credentials.v1",
                            new CandidatePayload(
                                    user.getName(),
                                    candidate.getEmail(),
                                    candidate.getCandidateNo(),
                                    rawPassword
                            ),
                            "identity-admin"
                    )
            );

            // 4) 상태 업데이트
            candidate.markEmailSent();

        } catch (Exception e) {
            // 실패한 경우 상태 표시
            candidate.markEmailFailed();
        }
    }
}
