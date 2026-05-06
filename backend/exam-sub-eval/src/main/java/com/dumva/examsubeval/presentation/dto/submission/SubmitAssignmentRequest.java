package com.dumva.examsubeval.presentation.dto.submission;

import com.dumva.examsubeval.application.dto.submission.SubmitAssignmentCommand;
import com.dumva.examsubeval.application.dto.submission.SubmitDebugCommand;
import com.dumva.examsubeval.domain.entity.mongo.SubmittedFile;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@Schema(description = "과제 문제 제출 요청")
public class SubmitAssignmentRequest {

    @Schema(description = "시험 ID", example = "1")
    private Long examId;

    @Schema(description = "문제 ID", example = "3")
    private Long problemId;

    @Schema(description = "프로그래밍 언어", example = "java")
    private String language;

    @Schema(description = "제출 파일 목록")
    private List<FileEntry> files;

    @Getter
    @Schema(description = "파일 정보")
    public static class FileEntry {
        @Schema(description = "파일 경로", example = "Main.java")
        private String path;

        @Schema(description = "파일 내용")
        private String content;

        private com.dumva.examsubeval.application.dto.FileEntry toFileEntry() {
            return new com.dumva.examsubeval.application.dto.FileEntry(path, content);
        }
    }

    public SubmitAssignmentCommand toCommand(Long candidateId, String candidateName, String candidateEmail) {
        return SubmitAssignmentCommand.builder()
                .candidateId(candidateId)
                .candidateName(candidateName)
                .candidateEmail(candidateEmail)
                .examId(examId)
                .problemId(problemId)
                .files(files.stream()
                        .map(SubmitAssignmentRequest.FileEntry::toFileEntry)
                        .toList())
                .language(language)
                .build();
    }
}