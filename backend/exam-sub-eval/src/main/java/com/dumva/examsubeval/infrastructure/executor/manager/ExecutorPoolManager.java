package com.dumva.examsubeval.infrastructure.executor.manager;

import com.dumva.common.exception.DumvaException;
import com.dumva.examsubeval.global.ErrorCode;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static com.dumva.examsubeval.infrastructure.executor.helper.IOStreamHelper.startStreamReader;

@Slf4j
@Component
public class ExecutorPoolManager {
    private final int POOL_SIZE = 5;

    // 런타임별 이미지
    private final String SPRING_IMAGE = "spring-runner:latest";
    private final String JAVA_IMAGE   = "java-runner:latest";

    private final BlockingQueue<Container> springPool = new LinkedBlockingQueue<>();
    private final BlockingQueue<Container> javaPool   = new LinkedBlockingQueue<>();

    @PostConstruct
    private void initPool() {
        log.info("[POOL] Spring 컨테이너 풀 초기화 시작");
        initRuntimePool("spring", SPRING_IMAGE, springPool);

        log.info("[POOL] Java 컨테이너 풀 초기화 시작");
        initRuntimePool("java", JAVA_IMAGE, javaPool);
    }

    /** 런타임별 풀 초기화 공통 로직 */
    private void initRuntimePool(String runtime, String image, BlockingQueue<Container> pool) {
        for (int i = 0; i < POOL_SIZE; i++) {
            String containerName = runtime + "-runner-" + i;
            try {
                // 기존 컨테이너 제거
                new ProcessBuilder("docker", "rm", "-f", containerName)
                        .redirectErrorStream(false).start().waitFor();

                // 새 컨테이너 실행
                List<String> runCmd = List.of(
                        "docker", "run", "-d",
                        "--name", containerName,
                        image,
                        "tail", "-f", "/dev/null"
                );
                log.info("[POOL] docker run 실행: {}", String.join(" ", runCmd));
                Process runProcess = new ProcessBuilder(runCmd).start();

                StringBuilder stdout = new StringBuilder();
                StringBuilder stderr = new StringBuilder();
                Thread tOut = startStreamReader(runProcess.getInputStream(), stdout);
                Thread tErr = startStreamReader(runProcess.getErrorStream(), stderr);

                int exitCode = runProcess.waitFor();
                tOut.join();
                tErr.join();

                if (exitCode != 0) {
                    log.error("[POOL] {} 컨테이너 생성 실패 ({}): {}", runtime, containerName, stderr);
                    continue;
                }

                pool.add(new Container(containerName));
                log.info("[POOL] {} 컨테이너 풀 초기화 완료: {}", runtime, containerName);
            } catch (Exception e) {
                log.error("[POOL] {} 컨테이너 초기화 실패: {}", runtime, e.getMessage(), e);
            }
        }
    }

    /** 컨테이너 가져오기 (runtime: spring/java) */
    public Container acquire(String runtime) {
        try {
            return switch (runtime.toLowerCase()) {
                case "spring" -> springPool.take();
                case "java"   -> javaPool.take();
                default -> {
                    log.error("[EXECUTOR] Unknown runtime [{}]", runtime);
                    throw new DumvaException(ErrorCode.UNMATCHED_EXECUTOR);
                }
            };
        } catch (Exception e) {
            log.error("[EXECUTOR] {}", runtime, e);
            throw new DumvaException(ErrorCode.UNMATCHED_EXECUTOR, e.getMessage());
        }
    }

    /** 컨테이너 반환 */
    public void release(String runtime, Container container) {
        switch (runtime.toLowerCase()) {
            case "spring" -> springPool.offer(container);
            case "java"   -> javaPool.offer(container);
            default -> log.warn("[POOL] Unknown runtime release: {}", runtime);
        }
    }

    /** 컨테이너 재생성 */
    public void recycle(Container container) {
        try {
            new ProcessBuilder("docker", "rm", "-f", container.getName())
                    .redirectErrorStream(false).start().waitFor();
            log.info("[POOL] 컨테이너 재생성 필요: {}", container.getName());
        } catch (Exception e) {
            log.error("[POOL] 컨테이너 재생성 실패: {}", e.getMessage(), e);
        }
    }
}
