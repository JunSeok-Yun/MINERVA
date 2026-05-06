package com.dumva.examsubeval.infrastructure.executor.helper;

import com.dumva.examsubeval.infrastructure.executor.helper.dto.FileEntry;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
@Component
public class IOStreamHelper {
    private static final long TIMEOUT_SECONDS = 1000;

    /** 공통: Tar 아카이브로 파일 스트림 생성 */
    public static void createTarStream(List<FileEntry> files, OutputStream outputStream)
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
    public static Thread startStreamReader(InputStream inputStream, StringBuilder output) {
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
        thread.setDaemon(true);
        thread.start();
        return thread;
    }

    /** 공통: 입출력 스트림 종료 */
    public static void joinStreamReaders(Thread stdoutReader, Thread stderrReader) {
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
