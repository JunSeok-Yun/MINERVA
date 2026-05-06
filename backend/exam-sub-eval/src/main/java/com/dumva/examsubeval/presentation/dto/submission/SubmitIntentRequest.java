package com.dumva.examsubeval.presentation.dto.submission;

import com.dumva.examsubeval.application.dto.submission.SubmitIntentCommand;
import com.dumva.examsubeval.domain.entity.mongo.IntentComment;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@Schema(description = "의도 파악 문제 제출 요청")
public class SubmitIntentRequest {

    @Schema(description = "시험 ID", example = "1")
    private Long examId;

    @Schema(description = "문제 ID", example = "2")
    private Long problemId;

    @Schema(description = "사용자 코멘트 목록")
    private List<Comment> userComments;

    @Getter
    @Schema(description = "의도 코멘트")
    public static class Comment {
        @Schema(description = "문제 번호", example = "1")
        private Integer questionNumber;

        @Schema(description = "코멘트 내용", example = "사용자 입력 검증을 수행합니다.")
        private String comment;

        public IntentComment toIntentComment() {
            return IntentComment.of(questionNumber, comment);
        }
    }

    public SubmitIntentCommand toCommand(Long candidateId, String candidateName, String candidateEmail) {
        List<IntentComment> comments = userComments.stream()
                .map(Comment::toIntentComment)
                .toList();

        return SubmitIntentCommand.of(
                candidateId,
                candidateName,
                candidateEmail,
                examId,
                problemId,
                comments
        );
    }
}