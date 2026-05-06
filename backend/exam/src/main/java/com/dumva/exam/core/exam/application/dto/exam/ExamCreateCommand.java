package com.dumva.exam.core.exam.application.dto.exam;

import com.dumva.exam.core.problem.application.dto.ProblemRequest;

import java.time.LocalDateTime;
import java.util.List;

public record ExamCreateCommand(
        Long examId,
        String examTitle,
        LocalDateTime startTime,
        LocalDateTime endTime,
        List<ProblemRequest> problems,
        Boolean isDraft
) {
}
