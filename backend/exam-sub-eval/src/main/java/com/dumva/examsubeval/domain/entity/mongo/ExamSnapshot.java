package com.dumva.examsubeval.domain.entity.mongo;

import com.dumva.examsubeval.domain.ProblemType;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 시험 정보 스냅샷
 * - 시험 종료 시 시험 및 문제 정보를 불변 스냅샷으로 저장
 * - 각 문제마다 시험 메타데이터를 포함
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Document(collection = "exam_snapshots")
@CompoundIndex(
        name = "idx_exam_problem",
        def = "{'examId': 1, 'problemId': 1}",
        unique = true
)
public class ExamSnapshot {

    @Id
    private String id;

    private Long examId;

    private Long authorId;

    private String examTitle;

    private LocalDateTime examStartTime;

    private LocalDateTime examEndTime;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    private Long problemId;

    private String title;

    private ProblemType problemType;

    private Integer totalQuestionCount;

    // CODE_REVIEW, INTENT용 문제 원본 코드
    private String problemCode;
    private String language;

    // CODE_REVIEW용 정답 정보
    private List<CodeReviewComment> solutionReviews;

    // INTENT용 정답 정보
    private List<IntentComment> solutionIntentComments;

    // ASSIGNMENT, DEBUG용 정답 정보
    private List<SubmittedFile> solutionFiles;
    private String solutionEntryPoint;

    public static ExamSnapshot createCodeReview(
            Long examId,
            Long authorId,
            String examTitle,
            LocalDateTime examStartTime,
            LocalDateTime examEndTime,
            Long problemId,
            String title,
            Integer totalQuestionCount,
            String problemCode,
            List<CodeReviewComment> solutionReviews,
            String language
    ) {
        ExamSnapshot snapshot = new ExamSnapshot();
        snapshot.examId = examId;
        snapshot.authorId = authorId;
        snapshot.examTitle = examTitle;
        snapshot.examStartTime = examStartTime;
        snapshot.examEndTime = examEndTime;
        snapshot.problemId = problemId;
        snapshot.title = title;
        snapshot.problemType = ProblemType.CODE_REVIEW;
        snapshot.totalQuestionCount = totalQuestionCount;
        snapshot.problemCode = problemCode;
        snapshot.solutionReviews = solutionReviews;
        snapshot.language = language;
        return snapshot;
    }

    public static ExamSnapshot createIntent(
            Long examId,
            Long authorId,
            String examTitle,
            LocalDateTime examStartTime,
            LocalDateTime examEndTime,
            Long problemId,
            String title,
            Integer totalQuestionCount,
            String problemCode,
            List<IntentComment> solutionIntentComments,
            String language
    ) {
        ExamSnapshot snapshot = new ExamSnapshot();
        snapshot.examId = examId;
        snapshot.authorId = authorId;
        snapshot.examTitle = examTitle;
        snapshot.examStartTime = examStartTime;
        snapshot.examEndTime = examEndTime;
        snapshot.problemId = problemId;
        snapshot.title = title;
        snapshot.problemType = ProblemType.INTENT;
        snapshot.totalQuestionCount = totalQuestionCount;
        snapshot.problemCode = problemCode;
        snapshot.solutionIntentComments = solutionIntentComments;
        snapshot.language = language;
        return snapshot;
    }

    public static ExamSnapshot createAssignment(
            Long examId,
            Long authorId,
            String examTitle,
            LocalDateTime examStartTime,
            LocalDateTime examEndTime,
            Long problemId,
            String title,
            Integer totalQuestionCount,
            List<SubmittedFile> solutionFiles,
            String language,
            String solutionEntryPoint
    ) {
        ExamSnapshot snapshot = new ExamSnapshot();
        snapshot.examId = examId;
        snapshot.authorId = authorId;
        snapshot.examTitle = examTitle;
        snapshot.examStartTime = examStartTime;
        snapshot.examEndTime = examEndTime;
        snapshot.problemId = problemId;
        snapshot.title = title;
        snapshot.problemType = ProblemType.ASSIGNMENT;
        snapshot.totalQuestionCount = totalQuestionCount;
        snapshot.solutionFiles = solutionFiles;
        snapshot.language = language;
        snapshot.solutionEntryPoint = solutionEntryPoint;
        return snapshot;
    }

    public static ExamSnapshot createDebug(
            Long examId,
            Long authorId,
            String examTitle,
            LocalDateTime examStartTime,
            LocalDateTime examEndTime,
            Long problemId,
            String title,
            Integer totalQuestionCount,
            List<SubmittedFile> solutionFiles,
            String language,
            String solutionEntryPoint
    ) {
        ExamSnapshot snapshot = new ExamSnapshot();
        snapshot.examId = examId;
        snapshot.authorId = authorId;
        snapshot.examTitle = examTitle;
        snapshot.examStartTime = examStartTime;
        snapshot.examEndTime = examEndTime;
        snapshot.problemId = problemId;
        snapshot.title = title;
        snapshot.problemType = ProblemType.DEBUG;
        snapshot.totalQuestionCount = totalQuestionCount;
        snapshot.solutionFiles = solutionFiles;
        snapshot.language = language;
        snapshot.solutionEntryPoint = solutionEntryPoint;
        return snapshot;
    }
}
