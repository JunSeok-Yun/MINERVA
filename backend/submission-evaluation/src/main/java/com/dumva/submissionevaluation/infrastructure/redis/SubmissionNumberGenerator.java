package com.dumva.submissionevaluation.infrastructure.redis;

import com.dumva.submissionevaluation.application.SubmissionService;
import com.dumva.submissionevaluation.domain.repository.SubmissionRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SubmissionNumberGenerator {

    private static final String SUBMISSION_NUMBER_KEY = "submission:number";

    private final StringRedisTemplate redisTemplate;
    private final SubmissionRepository submissionRepository;

    // TODO: 분산된 환경에서 동시에 init 실행될 시 set 과정에서 race condition 해결 필요
    @PostConstruct
    public void initialize() {
        try {
            String currentValue = redisTemplate.opsForValue().get(SUBMISSION_NUMBER_KEY);
            if (currentValue == null) {
                Long maxSubmissionNo = submissionRepository.getMaxSubmissionNo();
                redisTemplate.opsForValue().setIfAbsent(SUBMISSION_NUMBER_KEY, String.valueOf(maxSubmissionNo));
                log.info("Initialized submission:number = {}", maxSubmissionNo);
            }
        } catch (Exception e) {
            log.warn("Failed to initialize Redis submission number, will fallback to DB on first request", e);
        }
    }

    /**
     * Redis INCR을 사용하여 원자적으로 제출 번호를 생성합니다.
     * Redis 장애 시 DB max 조회로 폴백합니다.
     *
     * @return 생성된 제출 번호
     */
    public Long generate() {
        try {
            Long submissionNo = redisTemplate.opsForValue().increment(SUBMISSION_NUMBER_KEY);

            if (submissionNo == null) {
                log.warn("Redis INCR returned null, falling back to DB");
                return generateFromDatabase();
            }

            log.debug("Generated submission number from Redis: {}", submissionNo);
            return submissionNo;

        } catch (RedisConnectionFailureException e) {
            log.error("Redis connection failed, falling back to DB", e);
            return generateFromDatabase();
        } catch (Exception e) {
            log.error("Unexpected Redis error, falling back to DB", e);
            return generateFromDatabase();
        }
    }

    /**
     * DB에서 max submission_no를 조회하여 +1한 값을 반환합니다.
     * Redis 장애 시 폴백 메서드
     */
    private Long generateFromDatabase() {
        Long maxSubmissionNo = submissionRepository.getMaxSubmissionNo();
        Long nextSubmissionNo = maxSubmissionNo + 1;

        try {
            redisTemplate.opsForValue().set(SUBMISSION_NUMBER_KEY, String.valueOf(nextSubmissionNo));
            log.info("Synced submission number to Redis: {}", nextSubmissionNo);
        } catch (Exception e) {
            log.warn("Failed to sync submission number to Redis, continuing with DB fallback", e);
        }

        return nextSubmissionNo;
    }
}