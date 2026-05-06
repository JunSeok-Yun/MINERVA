package com.dumva.examsubeval.application.dto.submission;

import com.dumva.examsubeval.domain.entity.mongo.CodeReviewComment;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SubmitCodeReviewCommand {
    private Long candidateId;
    private String candidateName;
    private String candidateEmail;
    private Long examId;
    private Long problemId;
    private List<CodeReviewComment> codeReviewComments;

    public static SubmitCodeReviewCommand of(
            Long candidateId,
            String candidateName,
            String candidateEmail,
            Long examId,
            Long problemId,
            List<CodeReviewComment> codeReviewComments
    ) {
        SubmitCodeReviewCommand command = new SubmitCodeReviewCommand();
        command.candidateId = candidateId;
        command.candidateName = candidateName;
        command.candidateEmail = candidateEmail;
        command.examId = examId;
        command.problemId = problemId;
        command.codeReviewComments = codeReviewComments;
        return command;
    }
}