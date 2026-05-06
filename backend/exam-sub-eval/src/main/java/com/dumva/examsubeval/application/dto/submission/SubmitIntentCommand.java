package com.dumva.examsubeval.application.dto.submission;

import com.dumva.examsubeval.domain.entity.mongo.IntentComment;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SubmitIntentCommand {
    private Long candidateId;
    private String candidateName;
    private String candidateEmail;
    private Long examId;
    private Long problemId;
    private List<IntentComment> intentComments;

    public static SubmitIntentCommand of(
            Long candidateId,
            String candidateName,
            String candidateEmail,
            Long examId,
            Long problemId,
            List<IntentComment> intentComments
    ) {
        SubmitIntentCommand command = new SubmitIntentCommand();
        command.candidateId = candidateId;
        command.candidateName = candidateName;
        command.candidateEmail = candidateEmail;
        command.examId = examId;
        command.problemId = problemId;
        command.intentComments = intentComments;
        return command;
    }
}