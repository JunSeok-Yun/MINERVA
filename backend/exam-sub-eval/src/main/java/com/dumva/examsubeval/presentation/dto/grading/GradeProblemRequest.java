package com.dumva.examsubeval.presentation.dto.grading;

import com.dumva.examsubeval.application.dto.grading.GradeProblemCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Schema(description = "문제 채점 요청")
public class GradeProblemRequest {

    @Schema(description = "시험 ID", example = "1")
    private Long examId;

    @Schema(description = "응시자 ID", example = "100")
    private Long candidateId;

    @Schema(description = "문제 ID", example = "1")
    private Long problemId;

    @Schema(description = "맞은 질문 개수", example = "3")
    private Integer correctQuestionCount;

    @Schema(description = "총 질문 개수", example = "5")
    private Integer totalQuestionCount;

    @Schema(description = "문제 통과 여부", example = "true")
    private Boolean passed;

    public GradeProblemCommand toCommand(Long graderId) {
        return GradeProblemCommand.of(
                examId,
                candidateId,
                problemId,
                correctQuestionCount,
                totalQuestionCount,
                passed,
                graderId
        );
    }
}
