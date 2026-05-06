package com.dumva.exam.core.exam.application.dto.exam;

import com.dumva.exam.core.problem.application.dto.ProblemRequest;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.List;

public record ExamDraftSaveCommand(
        String examTitle,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime startTime,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime endTime,
        List<ProblemRequest> problems
) {
}
