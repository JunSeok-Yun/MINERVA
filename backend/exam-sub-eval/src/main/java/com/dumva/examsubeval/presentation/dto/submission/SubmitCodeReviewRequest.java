package com.dumva.examsubeval.presentation.dto.submission;

import com.dumva.examsubeval.application.dto.submission.SubmitCodeReviewCommand;
import com.dumva.examsubeval.domain.entity.mongo.CodeReviewComment;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@Schema(description = "코드 리뷰 문제 제출 요청")
public class SubmitCodeReviewRequest {

    @Schema(description = "시험 ID", example = "1")
    private Long examId;

    @Schema(description = "문제 ID", example = "1")
    private Long problemId;

    @Schema(description = "사용자 코멘트 목록")
    private List<Comment> userComments;

    @Getter
    @Schema(description = "코드 리뷰 코멘트")
    public static class Comment {
        @Schema(description = "문제 번호", example = "1")
        private Integer questionNumber;

        @Schema(description = "시작 라인", example = "10")
        private Integer startLine;

        @Schema(description = "종료 라인", example = "15")
        private Integer endLine;

        @Schema(description = "코멘트 내용", example = "SQL Injection 취약점이 발견되었습니다.")
        private String comment;

        public CodeReviewComment toCodeReviewComment() {
            return CodeReviewComment.of(questionNumber, startLine, endLine, comment);
        }
    }

    public SubmitCodeReviewCommand toCommand(Long candidateId, String candidateName, String candidateEmail) {
        List<CodeReviewComment> comments = userComments.stream()
                .map(Comment::toCodeReviewComment)
                .toList();

        return SubmitCodeReviewCommand.of(
                candidateId,
                candidateName,
                candidateEmail,
                examId,
                problemId,
                comments
        );
    }
}