package com.dumva.examsubeval.infrastructure.executor.helper;

import com.dumva.examsubeval.infrastructure.executor.helper.dto.FileEntry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.dumva.examsubeval.infrastructure.executor.helper.IOStreamHelper.createTarStream;

@Slf4j
@Component
public class ProcessHelper {
    private static final long TIMEOUT_SECONDS = 1000;

    /** 공통: 프로세스 실행 */
    public static Process startProcess(List<String> command, List<FileEntry> files) {
        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(false);
            Process process = pb.start();

            try (OutputStream stdin = process.getOutputStream()) {
                createTarStream(files, stdin);
                stdin.flush();
            }
            log.info("[EXECUTOR] 프로세스 시작");
            return process;
        } catch (IOException e) {
            log.error("[EXECUTOR] 프로세스 시작 실패", e);
            throw new RuntimeException(e);
        }
    }

    /** 공통: 프로세스 종료 대기 */
    public static int waitForProcess(Process process, StringBuilder stderr) {
        try {
            boolean finished = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                stderr.append("\nExecution timeout (").append(TIMEOUT_SECONDS).append("s)");
                return 124;
            }
            return process.exitValue();
        } catch (InterruptedException e) {
            log.error("[EXECUTOR] 프로세스 종료 대기 실패", e);
            throw new RuntimeException(e);
        }
    }

    /** 공통: 프로세스 워크스페이스 정리 */
    public static void cleanupWorkspace(String workspaceDir) {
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
