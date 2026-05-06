package com.dumva.examsubeval.application.dto.exam;

import com.dumva.examsubeval.domain.ProblemType;
import com.dumva.examsubeval.domain.entity.mongo.CodeReviewComment;
import com.dumva.examsubeval.domain.entity.mongo.ExamSnapshot;
import com.dumva.examsubeval.domain.entity.mongo.IntentComment;
import com.dumva.examsubeval.domain.entity.mongo.SubmittedFile;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class InitializeExamCommand {
    private String examTitle;
    private Long examId;
    private Long authorId;
    private LocalDateTime examStartTime;
    private LocalDateTime examEndTime;
    private List<ProblemData> problems;

    public static InitializeExamCommand of(String examTitle, Long examId, Long authorId, LocalDateTime examStartTime, LocalDateTime examEndTime, List<ProblemData> problems) {
        InitializeExamCommand command = new InitializeExamCommand();
        command.examTitle = examTitle;
        command.examId = examId;
        command.authorId = authorId;
        command.examStartTime = examStartTime;
        command.examEndTime = examEndTime;
        command.problems = problems;
        return command;
    }

    @Getter
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class ProblemData {
        private Long problemId;
        private String title;
        private ProblemType problemType;
        private Integer totalQuestionCount;

        // CODE_REVIEW, INTENT용
        private String problemCode;
        private List<CodeReviewComment> solutionReviews;
        private String language;

        // INTENT용
        private List<IntentComment> solutionIntentComments;

        // ASSIGNMENT, DEBUG용
        private List<SubmittedFile> solutionFiles;
        private String solutionEntryPoint;

        public static ProblemData ofCodeReview(
                Long problemId,
                String title,
                Integer totalQuestionCount,
                String problemCode,
                List<CodeReviewComment> solutionReviews,
                String language
        ) {
            ProblemData data = new ProblemData();
            data.problemId = problemId;
            data.title = title;
            data.problemType = ProblemType.CODE_REVIEW;
            data.totalQuestionCount = totalQuestionCount;
            data.problemCode = problemCode;
            data.solutionReviews = solutionReviews;
            data.language = language;
            return data;
        }

        public static ProblemData ofIntent(
                Long problemId,
                String title,
                Integer totalQuestionCount,
                String problemCode,
                List<IntentComment> solutionIntentComments,
                String language
        ) {
            ProblemData data = new ProblemData();
            data.problemId = problemId;
            data.title = title;
            data.problemType = ProblemType.INTENT;
            data.totalQuestionCount = totalQuestionCount;
            data.problemCode = problemCode;
            data.solutionIntentComments = solutionIntentComments;
            data.language = language;
            return data;
        }

        public static ProblemData ofAssignment(
                Long problemId,
                String title,
                Integer totalQuestionCount,
                List<SubmittedFile> solutionFiles,
                String language
        ) {
            ProblemData data = new ProblemData();
            data.problemId = problemId;
            data.title = title;
            data.problemType = ProblemType.ASSIGNMENT;
            data.totalQuestionCount = totalQuestionCount;
            data.solutionFiles = solutionFiles;
            data.language = language;
            return data;
        }

        public static ProblemData ofDebug(
                Long problemId,
                String title,
                Integer totalQuestionCount,
                List<SubmittedFile> solutionFiles,
                String language,
                String solutionEntryPoint
        ) {
            ProblemData data = new ProblemData();
            data.problemId = problemId;
            data.title = title;
            data.problemType = ProblemType.DEBUG;
            data.totalQuestionCount = totalQuestionCount;
            data.solutionFiles = solutionFiles;
            data.language = language;
            data.solutionEntryPoint = solutionEntryPoint;
            return data;
        }

        /**
         * Command DTO를 Domain Entity(ExamSnapshot)로 변환
         */
        public ExamSnapshot toSnapshot(Long examId, Long authorId, String examTitle, LocalDateTime examStartTime, LocalDateTime examEndTime) {
            return switch (problemType) {
                case CODE_REVIEW -> ExamSnapshot.createCodeReview(
                        examId,
                        authorId,
                        examTitle,
                        examStartTime,
                        examEndTime,
                        problemId,
                        title,
                        totalQuestionCount,
                        problemCode,
                        solutionReviews,
                        language
                );
                case INTENT -> ExamSnapshot.createIntent(
                        examId,
                        authorId,
                        examTitle,
                        examStartTime,
                        examEndTime,
                        problemId,
                        title,
                        totalQuestionCount,
                        problemCode,
                        solutionIntentComments,
                        language
                );
                case ASSIGNMENT -> ExamSnapshot.createAssignment(
                        examId,
                        authorId,
                        examTitle,
                        examStartTime,
                        examEndTime,
                        problemId,
                        title,
                        totalQuestionCount,
                        solutionFiles,
                        language,
                        solutionEntryPoint
                );
                case DEBUG -> ExamSnapshot.createDebug(
                        examId,
                        authorId,
                        examTitle,
                        examStartTime,
                        examEndTime,
                        problemId,
                        title,
                        totalQuestionCount,
                        solutionFiles,
                        language,
                        solutionEntryPoint
                );
            };
        }
    }
}
