package com.dumva.identityadmin.core.user.presentation;

import com.dumva.common.response.ApiResponse;
import com.dumva.identityadmin.core.user.application.CandidateEmailService;
import com.dumva.identityadmin.core.user.application.UserService;
import com.dumva.identityadmin.core.user.presentation.response.ExamCandidateListResponse;
import com.dumva.identityadmin.core.user.presentation.response.SendEmailSuccessResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Tag(name = "User", description = "사용자 및 응시자 관련 API")
public class UserController {
    private final UserService userService;
    private final CandidateEmailService candidateEmailService;

    @Operation(
            summary = "시험 응시자 목록 조회",
            description = "시험 ID(examId)를 기반으로 해당 시험에 등록된 응시자 목록을 조회합니다."
    )
    @GetMapping("/api/v1/user/candidates")
    public ApiResponse<ExamCandidateListResponse> getCandidatesOfExam(@RequestParam Long examId){
        return ApiResponse.ok(
                ExamCandidateListResponse.from(
                        userService.getCandidatesByExamId(examId)
                )
        );
    }

    @Operation(
            summary = "시험 응시자 메일 발송",
            description = "시험 ID(examId)를 기반으로 해당 시험에 등록된 응시자에게 메일을 발송합니다."
    )
    @PostMapping("/api/v1/user/{examId}/send-emails")
    public ApiResponse<SendEmailSuccessResponse> sendEmails(@PathVariable Long examId) {
        candidateEmailService.sendEmailsByExam(examId);
        return ApiResponse.ok(SendEmailSuccessResponse.ok());
    }
}
