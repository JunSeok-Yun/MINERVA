package com.dumva.problem.core.problem.infrastructure.redis;

import com.dumva.problem.core.problem.domain.repository.ProblemBaseRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProblemNumberGenerator {

    private static final String PROBLEM_NUMBER_KEY = "problem:number";
    private static final long STARTING_PROBLEM_NUMBER_BASE = 1000L;
    
    private final StringRedisTemplate redisTemplate;
    private final ProblemBaseRepository problemBaseRepository;

    // TODO: 분산된 환경에서 동시에 init 실행될 시 set 과정에서 race condition 해결 필요
    @PostConstruct
    public void initialize() {
        try {
            String currentValue = redisTemplate.opsForValue().get(PROBLEM_NUMBER_KEY);
            if (currentValue == null) {
                Long maxProblemNo = problemBaseRepository.getMaxProblemNo();
                long initialValue = Math.max(maxProblemNo, STARTING_PROBLEM_NUMBER_BASE);
                redisTemplate.opsForValue().setIfAbsent(PROBLEM_NUMBER_KEY, String.valueOf(initialValue));
            }
        } catch (Exception e) {
            log.warn("Failed to initialize Redis problem number, will fallback to DB on first request", e);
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
            Long problemNo = redisTemplate.opsForValue().increment(PROBLEM_NUMBER_KEY);

            if (problemNo == null) {
                log.warn("Redis INCR returned null, falling back to DB");
                return generateFromDatabase();
            }

            log.debug("Generated problem number from Redis: {}", problemNo);
            return problemNo;

        } catch (RedisConnectionFailureException e) {
            log.error("Redis connection failed, falling back to DB", e);
            return generateFromDatabase();
        } catch (Exception e) {
            log.error("Unexpected Redis error, falling back to DB", e);
            return generateFromDatabase();
        }
    }

    /**
     * DB에서 max problem_no를 조회하여 +1한 값을 반환합니다.
     * Redis 장애 시 폴백 메서드
     */
    private Long generateFromDatabase() {
        Long maxProblemNo = problemBaseRepository.getMaxProblemNo();
        long nextProblemNo = Math.max(maxProblemNo, STARTING_PROBLEM_NUMBER_BASE) + 1;

        try {
            redisTemplate.opsForValue().set(PROBLEM_NUMBER_KEY, String.valueOf(nextProblemNo));
            log.info("Synced problem number to Redis: {}", nextProblemNo);
        } catch (Exception e) {
            log.warn("Failed to sync problem number to Redis, continuing with DB fallback", e);
        }

        return nextProblemNo;
    }
}