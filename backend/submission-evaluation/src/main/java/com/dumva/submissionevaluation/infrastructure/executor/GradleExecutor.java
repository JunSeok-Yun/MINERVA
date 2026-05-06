package com.dumva.submissionevaluation.infrastructure.executor;

import com.dumva.submissionevaluation.application.dto.FileEntry;
import com.dumva.submissionevaluation.application.dto.assignment.AssignmentEvaluationCommand;
import com.dumva.submissionevaluation.infrastructure.executor.dto.CodeExecutorResponse;
import com.dumva.submissionevaluation.infrastructure.executor.manager.Container;
import com.dumva.submissionevaluation.infrastructure.executor.manager.ExecutorPoolManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.*;
import java.util.List;
import java.util.stream.Stream;

@Slf4j
@Component
@RequiredArgsConstructor
public class GradleExecutor extends BaseExecutor<AssignmentEvaluationCommand> {
    private final ExecutorPoolManager executorPoolManager;

    @Override
    public CodeExecutorResponse execute(AssignmentEvaluationCommand assignment) {
        String runtime = assignment.language();
        long startTime = System.currentTimeMillis();
        Container container = acquireContainer(runtime);

        String containerName = container.getName();
        log.info("[ACQUIRED EXECUTOR]: {}", containerName);

        List<String> command = List.of(
                "docker", "exec", "-i",
                containerName, "bash", "-c", "/entrypoint-gradle.sh"
        );

        List<FileEntry> files = Stream.concat(
                assignment.answerFiles().stream(),
                assignment.userFiles().stream()
        ).toList();

        Process process = startProcess(command, files);

        StringBuilder stdout = new StringBuilder();
        StringBuilder stderr = new StringBuilder();
        Thread stdoutReader = startStreamReader(process.getInputStream(), stdout, System.out);
        Thread stderrReader = startStreamReader(process.getErrorStream(), stderr, System.err);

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
    public Class<AssignmentEvaluationCommand> getGenericType() {
        return AssignmentEvaluationCommand.class;
    }

    private Container acquireContainer(String runtime) {
        try {
            return executorPoolManager.acquire(runtime);
        } catch (InterruptedException e) {
            log.error("[EXECUTOR] 컨테이너 획득 실패", e);
            throw new RuntimeException(e);
        }
    }

}
