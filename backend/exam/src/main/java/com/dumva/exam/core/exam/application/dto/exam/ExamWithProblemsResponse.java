package com.dumva.exam.core.exam.application.dto.exam;

import com.dumva.exam.core.problem.application.dto.ProblemResponse;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.List;

public record ExamWithProblemsResponse(
        Long examId,
        String examTitle,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime startTime,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime endTime,
        String authorUserName,
        String authorUserEmail,
        List<ProblemResponse> problems
) {
    public static ExamWithProblemsResponse of(
            Long examId,
            String examTitle,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String authorUserName,
            String authorUserEmail,
            List<ProblemResponse> problems
    ) {
        return new ExamWithProblemsResponse(
                examId,
                examTitle,
                startTime,
                endTime,
                authorUserName,
                authorUserEmail,
                problems
        );
    }

}
