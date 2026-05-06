package com.dumva.submissionevaluation.presentation.dto.codereview;

import com.dumva.submissionevaluation.application.dto.codereview.UserCodeReviewCommand;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "코드 리뷰 평가 요청")
public record CodeReviewRequest(
        @Schema(description = "사용자 코멘트 목록")
        @JsonProperty("userComments") List<Comment> userComments
) {
    @Schema(description = "코드 리뷰 코멘트")
    public record Comment(
            @Schema(description = "문제 번호", example = "1")
            @JsonProperty("questionNumber") int questionNumber,
            @Schema(description = "시작 라인", example = "10")
            @JsonProperty("startLine") int startLine,
            @Schema(description = "종료 라인", example = "15")
            @JsonProperty("endLine") int endLine,
            @Schema(description = "코멘트 내용", example = "SQL Injection 취약점이 발견되었습니다.")
            @JsonProperty("comment") String comment
    ) {}

    public List<UserCodeReviewCommand> toUserComments() {
        return userComments.stream()
                .map(dto -> UserCodeReviewCommand.of(
                        dto.questionNumber(),
                        dto.startLine(),
                        dto.endLine(),
                        dto.comment()
                ))
                .toList();
    }
}
