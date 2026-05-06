package com.dumva.submissionevaluation.infrastructure.executor;

import com.dumva.common.exception.DumvaException;
import com.dumva.submissionevaluation.application.dto.FileEntry;
import com.dumva.submissionevaluation.global.ErrorCode;
import com.dumva.submissionevaluation.infrastructure.executor.dto.CodeExecutorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public abstract class BaseExecutor<T> {
    private static final long TIMEOUT_SECONDS = 1000;


    public abstract CodeExecutorResponse execute(T request) ;

    // Executor가 처리하는 타입 반환
    public abstract Class<T> getGenericType();

    // 타입 안전하게 반환
    @SuppressWarnings("unchecked")
    public <U> BaseExecutor<U> forType(Class<U> type) {
        if (!getGenericType().equals(type)) {
            log.error("[UNMATCH EXECUTOR] Executor type mismatch: {} vs {}", getGenericType(), type);
            throw new DumvaException(ErrorCode.UNMATCHED_EXECUTOR);
        }
        return (BaseExecutor<U>) this;
    }

    /** 공통: Tar 아카이브로 파일 스트림 생성 */
    protected void createTarStream(List<FileEntry> files, OutputStream outputStream)
            throws IOException {

        try (TarArchiveOutputStream tarOut = new TarArchiveOutputStream(outputStream)) {
            tarOut.setLongFileMode(TarArchiveOutputStream.LONGFILE_POSIX);

            for (FileEntry file : files) {
                byte[] contentBytes = file.content().getBytes(StandardCharsets.UTF_8);
                TarArchiveEntry tarEntry = new TarArchiveEntry(file.path());
                tarEntry.setSize(contentBytes.length);

                tarOut.putArchiveEntry(tarEntry);
                tarOut.write(contentBytes);
                tarOut.closeArchiveEntry();
            }

            tarOut.finish();
        }
    }

    /** 공통: Stream 읽기 (stdout/stderr) */
    protected Thread startStreamReader(InputStream inputStream, StringBuilder output, PrintStream mirror) {
        Thread thread = new Thread(() -> {
            try (BufferedReader reader =
                         new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                String line;
                // readLine()이 데이터를 읽는 동안 블로킹되고, EOF를 만나면 null을 반환하여 루프를 종료함
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                    mirror.println(line);
                }
            } catch (IOException e) {
                log.error("스트림 읽기 중 오류 발생", e);
            }
        });
        thread.setDaemon(true);
        thread.start();
        return thread;
    }

    /** 공통: 프로세스 실행 */
    protected Process startProcess(List<String> command, List<FileEntry> files) {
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
    protected int waitForProcess(Process process, StringBuilder stderr) {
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

    /** 공통: 입출력 스트림 종료 */
    protected void joinReaders(Thread stdoutReader, Thread stderrReader) {
        long joinTimeout = TIMEOUT_SECONDS * 1000;
        try {
            stdoutReader.join(joinTimeout);
            if (stdoutReader.isAlive()) {
                stdoutReader.interrupt(); // 타임아웃 시 강제 인터럽트
                log.warn("[EXECUTOR] stdoutReader가 타임아웃({}ms) 내에 종료되지 않아 강제 인터럽트", joinTimeout);
            }

            stderrReader.join(joinTimeout);
            if (stderrReader.isAlive()) {
                stderrReader.interrupt(); // 타임아웃 시 강제 인터럽트
                log.warn("[EXECUTOR] stderrReader가 타임아웃({}ms) 내에 종료되지 않아 강제 인터럽트", joinTimeout);
            }
        } catch (InterruptedException e) {
            log.error("[EXECUTOR] 스트림 리더 종료 대기 실패", e);
            // 인터럽트 발생 시에도 안전하게 스레드 종료를 시도
            stdoutReader.interrupt();
            stderrReader.interrupt();
            throw new RuntimeException(e);
        }
    }
}
