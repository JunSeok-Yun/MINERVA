package com.dumva.examsubeval.application;

import com.dumva.common.exception.DumvaException;
import com.dumva.examsubeval.global.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class SseJobProcessService {

    private final Map<String, SseEmitter> emitters = new ConcurrentHashMap<>();

    public SseEmitter create(String submissionId) {
        // 60초 타임아웃
        SseEmitter emitter = new SseEmitter(600_000L);
        emitter.onCompletion(() -> emitters.remove(submissionId));
        emitter.onTimeout(() -> emitters.remove(submissionId));
        emitters.put(submissionId, emitter);
        return emitter;
    }

    public Optional<SseEmitter> get(String submissionId) {
        return Optional.ofNullable(emitters.get(submissionId));
    }

    public void send(String submissionId, String event, Object data) {
        get(submissionId).ifPresent(emitter -> {
            try {
                emitter.send(SseEmitter.event()
                        .name(event)
                        .data(data));
            } catch (IOException e) {
                emitters.remove(submissionId);
            }
        });
    }

    public void complete(String submissionId) {
        // 맵에서 Emitter를 원자적으로 제거하며, 존재할 경우에만 complete 호출
        SseEmitter emitter = emitters.remove(submissionId);
        if (emitter != null) {
            emitter.complete();
        }
    }

    public void cancel(String jobId) {
        // 맵에서 Emitter를 원자적으로 제거하며, 존재할 경우에만 completeWithError 호출
        SseEmitter emitter = emitters.remove(jobId);
        if (emitter != null) {
            emitter.completeWithError(new DumvaException(ErrorCode.EXECUTOR_SERVICE_UNAVAILABLE));
        }
    }
}