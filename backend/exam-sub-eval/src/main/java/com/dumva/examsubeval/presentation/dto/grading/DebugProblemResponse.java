package com.dumva.examsubeval.presentation.dto.grading;

import com.dumva.examsubeval.application.dto.grading.GradingPageResult;
import com.dumva.examsubeval.domain.GradingStatus;
import com.dumva.examsubeval.domain.ProblemType;
import com.dumva.examsubeval.domain.entity.mongo.SubmittedFile;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Schema(description = "디버깅 문제 채점 데이터")
public class DebugProblemResponse implements ProblemResponse {

    @Schema(description = "문제 ID", example = "4")
    private Long problemId;

    @Schema(description = "문제 제목", example = "디버깅 문제")
    private String title;

    @Schema(description = "문제 유형", example = "DEBUG")
    private ProblemType problemType;

    @Schema(description = "정답 파일 목록")
    private List<SubmittedFile> solutionFiles;

    @Schema(description = "언어", example = "python")
    private String language;

    @Schema(description = "정답 진입점")
    private String solutionEntryPoint;

    @Schema(description = "제출 데이터 ID")
    private String submissionDataId;

    @Schema(description = "제출 번호", example = "2")
    private Integer submissionNumber;

    @Schema(description = "응시자 제출 파일 목록")
    private List<SubmittedFile> candidateSubmittedFiles;

    @Schema(description = "응시자 언어", example = "python")
    private String candidateLanguage;

    @Schema(description = "응시자 진입점")
    private String candidateEntryPoint;

    @Schema(description = "제출 시간")
    private LocalDateTime submittedAt;

    @Schema(description = "채점 상태", example = "GRADED")
    private GradingStatus gradingStatus;

    @Schema(description = "문제 통과 여부", example = "false")
    private Boolean passed;

    @Schema(description = "채점자 ID", example = "200")
    private Long graderId;

    @Schema(description = "자동 채점 결과 (테스트 케이스 정보)")
    private com.dumva.examsubeval.domain.entity.mongo.GradingResult gradingResult;

    public static DebugProblemResponse from(GradingPageResult.ProblemGradingData data) {
        DebugProblemResponse response = new DebugProblemResponse();
        response.problemId = data.getProblemId();
        response.title = data.getTitle();
        response.problemType = data.getProblemType();
        response.solutionFiles = data.getSolutionFiles();
        response.language = data.getLanguage();
        response.solutionEntryPoint = data.getSolutionEntryPoint();
        response.submissionDataId = data.getSubmissionDataId();
        response.submissionNumber = data.getSubmissionNumber();
        response.candidateSubmittedFiles = data.getCandidateSubmittedFiles();
        response.candidateLanguage = data.getCandidateLanguage();
        response.candidateEntryPoint = data.getCandidateEntryPoint();
        response.submittedAt = data.getSubmittedAt();
        response.gradingStatus = data.getGradingStatus();
        response.passed = data.getPassed();
        response.graderId = data.getGraderId();
        response.gradingResult = data.getGradingResult();
        return response;
    }
}