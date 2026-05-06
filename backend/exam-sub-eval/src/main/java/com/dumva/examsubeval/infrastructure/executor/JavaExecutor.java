package com.dumva.examsubeval.infrastructure.executor;

import com.dumva.examsubeval.application.dto.debug.DebugExecutionBundle;
import com.dumva.examsubeval.infrastructure.executor.helper.dto.FileEntry;
import com.dumva.examsubeval.infrastructure.executor.manager.Container;
import com.dumva.examsubeval.infrastructure.executor.manager.ExecutorPoolManager;
import com.dumva.examsubeval.infrastructure.executor.response.CodeExecutorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static com.dumva.examsubeval.infrastructure.executor.helper.ProcessHelper.cleanupWorkspace;

@Slf4j
@Component
@RequiredArgsConstructor
public class JavaExecutor extends BaseExecutor<DebugExecutionBundle> {
    private final ExecutorPoolManager executorPoolManager;

    private static final String ENTRY_POINT = "Main.java";

    @Override
    public CodeExecutorResponse execute(DebugExecutionBundle debugCode) {
        String runtime = debugCode.language();
        Container container = executorPoolManager.acquire(runtime);
        String containerName = container.getName();
        log.info("Acquired container: {}", containerName);

        // UUID 기반 workspace 생성
        String workspaceDir = "workspace/" + UUID.randomUUID();
        try { Files.createDirectories(Path.of(workspaceDir)); }
        catch (IOException e) { throw new RuntimeException("Workspace 생성 실패", e); }

        // input.txt 생성
        Path inputFile = Path.of(workspaceDir, "input.txt");
        try { Files.writeString(inputFile, debugCode.input()); }
        catch (IOException e) { throw new RuntimeException("input.txt 생성 실패", e); }

        // tar 생성용 파일 목록
        List<FileEntry> allFiles = Stream.concat(
                debugCode.files().stream().map(FileEntry::convertForExecutor),
                Stream.of(new FileEntry("input.txt", debugCode.input()))
        ).toList();

        List<String> command = List.of(
                "docker", "exec", "-i",
                containerName, "/entrypoint-java.sh", ENTRY_POINT
        );

        long startTime = System.currentTimeMillis();
        Process process = startProcess(command, allFiles);
        long executionTime = System.currentTimeMillis() - startTime;


        StringBuilder stdout = new StringBuilder();
        StringBuilder stderr = new StringBuilder();
        Thread stdoutReader = startStreamReader(process.getInputStream(), stdout);
        Thread stderrReader = startStreamReader(process.getErrorStream(), stderr);

        int exitCode = waitForProcess(process, stderr);

        // 프로세스 종료 직후 상태 확인 로그
        log.info("process exitValue: {}", process.exitValue());
        log.info("stdoutReader alive: {}", stdoutReader.isAlive());
        log.info("stderrReader alive: {}", stderrReader.isAlive());

        // stream 강제 종료 → reader thread가 EOF를 받도록
        try {
            process.getInputStream().close();
            process.getErrorStream().close();
        } catch (IOException e) {
            log.warn("프로세스 스트림 닫기 실패", e);
        }

        joinReaders(stdoutReader, stderrReader);

        executorPoolManager.release(runtime, container);

        cleanupWorkspace(workspaceDir);

        return CodeExecutorResponse.builder()
                .stdout(stdout.toString())
                .stderr(stderr.toString())
                .exitCode(exitCode)
                .executionTimeMs(executionTime)
                .build();
    }

    @Override
    public Class<DebugExecutionBundle> getGenericType() {
        return DebugExecutionBundle.class;
    }
}
