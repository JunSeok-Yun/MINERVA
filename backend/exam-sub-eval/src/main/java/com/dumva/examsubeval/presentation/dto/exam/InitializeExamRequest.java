package com.dumva.examsubeval.presentation.dto.exam;

import com.dumva.examsubeval.application.dto.exam.InitializeExamCommand;
import com.dumva.examsubeval.domain.ProblemType;
import com.dumva.examsubeval.domain.entity.mongo.CodeReviewComment;
import com.dumva.examsubeval.domain.entity.mongo.IntentComment;
import com.dumva.examsubeval.domain.entity.mongo.SubmittedFile;
import com.dumva.examsubeval.infrastructure.examploblem.ProblemClient;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@NoArgsConstructor
@Schema(description = "시험 초기화 요청")
public class InitializeExamRequest {

    @Schema(description = "시험 제목", example = "Java 백엔드 개발자 채용 시험")
    private String examTitle;

    @Schema(description = "시험 ID", example = "1")
    private Long examId;

    @Schema(description = "출제자 ID", example = "123")
    private Long authorId;

    @Schema(description = "시험 시작 시간", example = "2025-01-17T10:00:00")
    private LocalDateTime examStartTime;

    @Schema(description = "시험 종료 시간", example = "2025-01-17T12:00:00")
    private LocalDateTime examEndTime;

    @Schema(description = "문제 목록")
    private List<ProblemDataRequest> problems;

    public InitializeExamCommand toCommand(ProblemClient problemClient) {
        List<InitializeExamCommand.ProblemData> problemDataList = problems.stream()
                .map(problem -> problem.toProblemData(problemClient))
                .toList();

        return InitializeExamCommand.of(examTitle, examId, authorId, examStartTime, examEndTime, problemDataList);
    }

    @Getter
    @NoArgsConstructor
    @Schema(description = "문제 데이터")
    public static class ProblemDataRequest {

        @Schema(description = "문제 ID", example = "1")
        private Long problemId;

        @Schema(description = "문제 제목", example = "코드 리뷰 문제")
        private String title;

        @Schema(description = "문제 유형", example = "CODE_REVIEW")
        private ProblemType problemType;

        @Schema(description = "총 질문 개수", example = "5")
        private Integer totalQuestionCount;

        @Schema(description = "문제 원본 코드 (CODE_REVIEW, INTENT용)")
        private String problemCode;

        @Schema(description = "정답 리뷰 목록 (CODE_REVIEW용)")
        private List<CodeReviewComment> solutionReviews;

        @Schema(description = "언어 (CODE_REVIEW, INTENT, ASSIGNMENT, DEBUG용)")
        private String language;

        @Schema(description = "정답 의도 코멘트 목록 (INTENT용)")
        private List<IntentComment> solutionIntentComments;

        @Schema(description = "정답 파일 목록 (ASSIGNMENT, DEBUG용)")
        private List<SubmittedFile> solutionFiles;

        @Schema(description = "정답 진입점 (DEBUG용)")
        private String solutionEntryPoint;

        public InitializeExamCommand.ProblemData toProblemData(ProblemClient problemClient) {
            return switch (problemType) {
                case CODE_REVIEW -> InitializeExamCommand.ProblemData.ofCodeReview(
                        problemId, title, totalQuestionCount, problemCode, solutionReviews, language
                );
                case INTENT -> InitializeExamCommand.ProblemData.ofIntent(
                        problemId, title, totalQuestionCount, problemCode, solutionIntentComments, language
                );
                case ASSIGNMENT -> {
                    int testCaseCount = problemClient.getAssignmentProblem(problemId).files().size();
                    yield InitializeExamCommand.ProblemData.ofAssignment(
                            problemId, title, testCaseCount, solutionFiles, language
                    );
                }
                case DEBUG -> {
                    int testCaseCount = problemClient.getDebugProblem(problemId).data().size();
                    yield InitializeExamCommand.ProblemData.ofDebug(
                            problemId, title, testCaseCount, solutionFiles, language, solutionEntryPoint
                    );
                }
            };
        }
    }
}
