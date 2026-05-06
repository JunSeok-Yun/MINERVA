package com.dumva.submissionevaluation.infrastructure.executor;

import com.dumva.submissionevaluation.application.dto.FileEntry;
import com.dumva.submissionevaluation.application.dto.debug.UserDebugCommand;
import com.dumva.submissionevaluation.infrastructure.executor.dto.CodeExecutorResponse;
import com.dumva.submissionevaluation.infrastructure.executor.manager.Container;
import com.dumva.submissionevaluation.infrastructure.executor.manager.ExecutorPoolManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;


@Slf4j
@Component
@RequiredArgsConstructor
public class JavaExecutor extends BaseExecutor<UserDebugCommand> {
    private final ExecutorPoolManager executorPoolManager;

    private static final String ENTRY_POINT = "Main.java";

    @Override
    public CodeExecutorResponse execute(UserDebugCommand assignment) {
        String runtime = assignment.language();
        long startTime = System.currentTimeMillis();
        Container container = acquireContainer(runtime);
        String containerName = container.getName();
        log.info("Acquired container: {}", containerName);

        // UUID 기반 workspace 생성
        String workspaceDir = "workspace/" + UUID.randomUUID();
        try { Files.createDirectories(Path.of(workspaceDir)); }
        catch (IOException e) { throw new RuntimeException("Workspace 생성 실패", e); }

        // input.txt 생성
        Path inputFile = Path.of(workspaceDir, "input.txt");
        try { Files.writeString(inputFile, assignment.input()); }
        catch (IOException e) { throw new RuntimeException("input.txt 생성 실패", e); }

        // tar 생성용 파일 목록
        List<FileEntry> allFiles = new ArrayList<>(assignment.files());
        allFiles.add(new FileEntry("input.txt", assignment.input()));

        List<String> command = List.of(
                "docker", "exec", "-i",
                containerName, "/entrypoint-java.sh", ENTRY_POINT
        );

        Process process = startProcess(command, allFiles);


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

        cleanupWorkspace(workspaceDir);

        return CodeExecutorResponse.builder()
                .stdout(stdout.toString())
                .stderr(stderr.toString())
                .exitCode(exitCode)
                .executionTimeMs(executionTime)
                .build();
    }

    @Override
    public Class<UserDebugCommand> getGenericType() {
        return UserDebugCommand.class;
    }


    private Container acquireContainer(String runtime) {
        try {
            return executorPoolManager.acquire(runtime);
        } catch (InterruptedException e) {
            log.error("[EXECUTOR] 컨테이너 획득 실패", e);
            throw new RuntimeException(e);
        }
    }


    private void cleanupWorkspace(String workspaceDir) {
        try {
            Path dir = Path.of(workspaceDir);
            if (Files.exists(dir)) {
                Files.walk(dir)
                        .sorted(Comparator.reverseOrder())
                        .map(Path::toFile)
                        .forEach(File::delete);
            }
        } catch (IOException e) {
            log.warn("임시 workspace 삭제 실패: {}", workspaceDir, e);
        }
    }
}


