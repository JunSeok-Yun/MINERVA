package com.dumva.examsubeval.presentation.dto.grading;

import com.dumva.examsubeval.application.dto.grading.GradingPageResult;
import com.dumva.examsubeval.domain.GradingStatus;
import com.dumva.examsubeval.domain.ProblemType;
import com.dumva.examsubeval.domain.entity.mongo.CodeReviewComment;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Schema(description = "코드 리뷰 문제 채점 데이터")
public class CodeReviewProblemResponse implements ProblemResponse {

    @Schema(description = "문제 ID", example = "1")
    private Long problemId;

    @Schema(description = "문제 제목", example = "코드 리뷰 문제")
    private String title;

    @Schema(description = "문제 유형", example = "CODE_REVIEW")
    private ProblemType problemType;

    @Schema(description = "총 질문 개수", example = "5")
    private Integer totalQuestionCount;

    @Schema(description = "문제 원본 코드")
    private String problemCode;

    @Schema(description = "정답 리뷰 목록")
    private List<CodeReviewComment> solutionReviews;

    @Schema(description = "언어", example = "java")
    private String language;

    @Schema(description = "제출 데이터 ID")
    private String submissionDataId;

    @Schema(description = "제출 번호", example = "3")
    private Integer submissionNumber;

    @Schema(description = "응시자 코드 리뷰 코멘트 목록")
    private List<CodeReviewComment> candidateCodeReviewComments;

    @Schema(description = "제출 시간")
    private LocalDateTime submittedAt;

    @Schema(description = "채점 상태", example = "PENDING")
    private GradingStatus gradingStatus;

    @Schema(description = "맞은 질문 개수", example = "3")
    private Integer correctQuestionCount;

    @Schema(description = "문제 통과 여부", example = "true")
    private Boolean passed;

    @Schema(description = "채점자 ID", example = "200")
    private Long graderId;

    public static CodeReviewProblemResponse from(GradingPageResult.ProblemGradingData data) {
        CodeReviewProblemResponse response = new CodeReviewProblemResponse();
        response.problemId = data.getProblemId();
        response.title = data.getTitle();
        response.problemType = data.getProblemType();
        response.totalQuestionCount = data.getTotalQuestionCount();
        response.problemCode = data.getProblemCode();
        response.solutionReviews = data.getSolutionReviews();
        response.language = data.getLanguage();
        response.submissionDataId = data.getSubmissionDataId();
        response.submissionNumber = data.getSubmissionNumber();
        response.candidateCodeReviewComments = data.getCandidateCodeReviewComments();
        response.submittedAt = data.getSubmittedAt();
        response.gradingStatus = data.getGradingStatus();
        response.correctQuestionCount = data.getCorrectQuestionCount();
        response.passed = data.getPassed();
        response.graderId = data.getGraderId();
        return response;
    }
}