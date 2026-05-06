package com.dumva.exam.core.problem.presentation;

import com.dumva.common.response.ApiResponse;
import com.dumva.exam.core.problem.application.ProblemSolutionService;
import com.dumva.exam.core.problem.application.dto.assignment.AssignmentSolutionResponse;
import com.dumva.exam.core.problem.application.dto.debugging.DebuggingSolutionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/exams")
@RequiredArgsConstructor
public class ExamProblemSolutionController {

    private final ProblemSolutionService problemSolutionService;

    @GetMapping("/{problemId}/solutions/debugging")
    public ApiResponse<DebuggingSolutionResponse> getDebuggingSolution(
            @PathVariable Long problemId
    ) {
        DebuggingSolutionResponse response = problemSolutionService.getDebuggingSolution(problemId);

        return ApiResponse.ok(response);
    }

    @GetMapping("/{problemId}/solutions/assignment")
    public ApiResponse<AssignmentSolutionResponse> getAssignmentSolution(
            @PathVariable Long problemId
    ) {
        AssignmentSolutionResponse response = problemSolutionService.getAssignmentSolution(problemId);

        return ApiResponse.ok(response);
    }
}
