package com.dumva.exam.core.problem.application;

import com.dumva.exam.core.problem.application.dto.ProblemRequest;

public interface ProblemSaveStrategy {

    Long saveProblem(ProblemRequest request, Long authorId, String authorName, String authorEmail);
}
