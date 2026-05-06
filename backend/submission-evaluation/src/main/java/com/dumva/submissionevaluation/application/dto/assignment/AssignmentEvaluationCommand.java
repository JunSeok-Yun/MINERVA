package com.dumva.submissionevaluation.application.dto.assignment;

import com.dumva.submissionevaluation.application.dto.FileEntry;

import java.util.List;

public record AssignmentEvaluationCommand(
        String language,
        List<FileEntry> userFiles,
        List<FileEntry> answerFiles
) {
    public static AssignmentEvaluationCommand from(UserAssignmentCommand users, AssignmentSolutionCommand answer) {
        return new AssignmentEvaluationCommand(users.language(), users.files(), answer.files());
    }

    public static AssignmentEvaluationCommand from(UserAssignmentCommand assignment) {
        return new AssignmentEvaluationCommand(assignment.language(), List.of(), assignment.files());
    }
}
