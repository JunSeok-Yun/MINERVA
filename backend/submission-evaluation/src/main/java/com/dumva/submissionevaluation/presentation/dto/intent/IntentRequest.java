package com.dumva.submissionevaluation.presentation.dto.intent;

import com.dumva.submissionevaluation.application.dto.intent.UserIntentCommand;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "의도 평가 요청")
public record IntentRequest(
        @Schema(description = "사용자 코멘트 목록")
        @JsonProperty("userComments") List<Comment> userComments
) {
    @Schema(description = "의도 코멘트")
    public record Comment(
            @Schema(description = "문제 번호", example = "1")
            @JsonProperty("questionNumber") int questionNumber,
            @Schema(description = "코멘트 내용", example = "사용자 입력 검증을 수행합니다.")
            @JsonProperty("comment") String comment
    ) {
    }

    public List<UserIntentCommand> toUserIntents() {
        return userComments.stream()
                .map(dto -> UserIntentCommand.of(
                        dto.questionNumber(),
                        dto.comment()
                ))
                .toList();
    }
}
