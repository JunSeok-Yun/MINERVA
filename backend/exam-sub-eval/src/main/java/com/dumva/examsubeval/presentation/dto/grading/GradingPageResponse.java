package com.dumva.examsubeval.presentation.dto.grading;

import com.dumva.examsubeval.application.dto.grading.GradingPageResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Schema(description = "채점 페이지 응답")
public class GradingPageResponse {

    @Schema(description = "시험 ID", example = "1")
    private Long examId;

    @Schema(description = "응시자 ID", example = "100")
    private Long candidateId;

    @Schema(description = "응시자 이름", example = "홍길동")
    private String candidateName;

    @Schema(description = "응시자 이메일", example = "hong@example.com")
    private String candidateEmail;

    @Schema(description = "문제 목록")
    private List<? extends ProblemResponse> problems;

    public static GradingPageResponse from(GradingPageResult result) {
        GradingPageResponse response = new GradingPageResponse();
        response.examId = result.getExamId();
        response.candidateId = result.getCandidateId();
        response.candidateName = result.getCandidateName();
        response.candidateEmail = result.getCandidateEmail();
        response.problems = result.getProblems().stream()
                .map(GradingPageResponse::createProblemResponse)
                .toList();
        return response;
    }

    private static ProblemResponse createProblemResponse(GradingPageResult.ProblemGradingData data) {
        return switch (data.getProblemType()) {
            case CODE_REVIEW -> CodeReviewProblemResponse.from(data);
            case INTENT -> IntentProblemResponse.from(data);
            case ASSIGNMENT -> AssignmentProblemResponse.from(data);
            case DEBUG -> DebugProblemResponse.from(data);
        };
    }
}