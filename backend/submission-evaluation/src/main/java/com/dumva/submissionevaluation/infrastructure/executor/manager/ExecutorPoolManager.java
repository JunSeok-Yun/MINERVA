package com.dumva.submissionevaluation.infrastructure.executor.manager;

import com.dumva.common.exception.DumvaException;
import com.dumva.submissionevaluation.global.ErrorCode;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Slf4j
@Component
public class ExecutorPoolManager {

    private final int POOL_SIZE = 10;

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
    public Container acquire(String runtime) throws InterruptedException {
        return switch (runtime.toLowerCase()) {
            case "spring" -> springPool.take();
            case "java"   -> javaPool.take();
            default -> {
                log.error("[EXECUTOR] Unknown runtime [{}]", runtime);
                throw new DumvaException(ErrorCode.UNMATCHED_EXECUTOR);
            }
        };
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

    /** Thread로 스트림 읽기 (stdout/stderr) */
    private Thread startStreamReader(InputStream inputStream, StringBuilder output) {
        Thread thread = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            } catch (IOException e) {
                log.error("[POOL] 스트림 읽기 오류", e);
            }
        });
        thread.start();
        return thread;
    }
}
