package com.dumva.examsubeval.presentation.dto.exam;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Schema(description = "시험 초기화 응답")
public class InitializeExamResponse {

    @Schema(description = "성공 여부", example = "true")
    private boolean success;

    public static InitializeExamResponse success() {
        InitializeExamResponse response = new InitializeExamResponse();
        response.success = true;
        return response;
    }
}
