package com.dumva.examsubeval.application.dto.submission;

import com.dumva.examsubeval.application.dto.FileEntry;
import com.dumva.examsubeval.domain.entity.mongo.CandidateSubmissionData;
import com.dumva.examsubeval.domain.entity.mongo.SubmittedFile;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class SubmitDebugCommand {
    private Long candidateId;
    private String candidateName;
    private String candidateEmail;
    private Long examId;
    private Long problemId;
    private String jobId;
    private List<FileEntry> files;
    private String language;
    private String entryPoint;

    public CandidateSubmissionData toEntity(Integer submissionNumber) {
        return CandidateSubmissionData.createDebug(
                candidateId,
                candidateName,
                candidateEmail,
                examId,
                problemId,
                submissionNumber,
                files.stream().map(file -> SubmittedFile.of(file.content(), file.path())).toList(),
                language,
                entryPoint
        );
    }
}