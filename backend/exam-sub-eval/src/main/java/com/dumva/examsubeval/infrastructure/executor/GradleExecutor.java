package com.dumva.examsubeval.infrastructure.executor;

import com.dumva.examsubeval.application.dto.assignment.AssignmentExecutionBundle;
import com.dumva.examsubeval.infrastructure.executor.helper.dto.FileEntry;
import com.dumva.examsubeval.infrastructure.executor.manager.Container;
import com.dumva.examsubeval.infrastructure.executor.manager.ExecutorPoolManager;
import com.dumva.examsubeval.infrastructure.executor.response.CodeExecutorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class GradleExecutor extends BaseExecutor<AssignmentExecutionBundle> {
    private final ExecutorPoolManager executorPoolManager;

    @Override
    public CodeExecutorResponse execute(AssignmentExecutionBundle bundle) {
        String runtime = "spring";
        long startTime = System.currentTimeMillis();
        Container container = executorPoolManager.acquire(runtime);

        String containerName = container.getName();
        log.info("[ACQUIRED EXECUTOR]: {}", containerName);

        List<String> command = List.of(
                "docker", "exec", "-i",
                containerName, "bash", "-c", "/entrypoint-gradle.sh"
        );

        List<FileEntry> files = bundle.concatFile();

        Process process = startProcess(command, files);

        StringBuilder stdout = new StringBuilder();
        StringBuilder stderr = new StringBuilder();
        Thread stdoutReader = startStreamReader(process.getInputStream(), stdout);
        Thread stderrReader = startStreamReader(process.getErrorStream(), stderr);

        int exitCode = waitForProcess(process, stderr);

        // 프로세스 종료 직후 상태 확인 로그
        log.info("process exitValue: {}", process.exitValue());
        log.info("stdoutReader alive: {}", stdoutReader.isAlive());
        log.info("stderrReader alive: {}", stderrReader.isAlive());

        // **stream 강제 종료 → reader thread가 EOF를 받도록**
        try {
            process.getInputStream().close();
            process.getErrorStream().close();
        } catch (IOException e) {
            log.warn("프로세스 스트림 닫기 실패", e);
        }

        joinReaders(stdoutReader, stderrReader);

        executorPoolManager.release(runtime, container);
        long executionTime = System.currentTimeMillis() - startTime;

        return CodeExecutorResponse.builder()
                .stdout(stdout.toString())
                .stderr(stderr.toString())
                .exitCode(exitCode)
                .executionTimeMs(executionTime)
                .build();
    }

    @Override
    public Class<AssignmentExecutionBundle> getGenericType() {
        return AssignmentExecutionBundle.class;
    }
}
