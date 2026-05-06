package com.dumva.examsubeval.infrastructure.executor;


import com.dumva.common.exception.DumvaException;
import com.dumva.examsubeval.global.ErrorCode;
import com.dumva.examsubeval.infrastructure.executor.helper.IOStreamHelper;
import com.dumva.examsubeval.infrastructure.executor.helper.ProcessHelper;
import com.dumva.examsubeval.infrastructure.executor.helper.dto.FileEntry;
import com.dumva.examsubeval.infrastructure.executor.response.CodeExecutorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public abstract class BaseExecutor<T> {

    // Executor 실행
    public abstract CodeExecutorResponse execute(T request) ;

    // Executor가 처리하는 타입 반환
    public abstract Class<T> getGenericType();

    // 타입 안전하게 반환
    @SuppressWarnings("unchecked")
    public <U> BaseExecutor<U> forType(Class<U> type) {
        if (!getGenericType().equals(type)) {
            String errorLog = "Executor type mismatch: " +getGenericType() + " vs " +type;
            log.error(errorLog);
            throw new DumvaException(ErrorCode.UNMATCHED_EXECUTOR, errorLog);
        }
        return (BaseExecutor<U>) this;
    }

    protected void createTarStream(List<FileEntry> files, OutputStream outputStream) {
        try {
            IOStreamHelper.createTarStream(files, outputStream);
        } catch (IOException e) {
            throw new DumvaException(ErrorCode.FAILED_IO_STREAM, e.getMessage());
        }
    }

    protected Thread startStreamReader(InputStream inputStream, StringBuilder output) {
        return IOStreamHelper.startStreamReader(inputStream, output);
    }

    protected Process startProcess(List<String> command, List<FileEntry> files) {
        return ProcessHelper.startProcess(command, files);
    }

    protected int waitForProcess(Process process, StringBuilder stderr) {
        return ProcessHelper.waitForProcess(process, stderr);
    }

    protected void joinReaders(Thread stdoutReader, Thread stderrReader) {
        IOStreamHelper.joinStreamReaders(stdoutReader, stderrReader);
    }

}
