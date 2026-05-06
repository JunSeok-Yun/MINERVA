package com.dumva.exam.core.exam.presentation;

import com.dumva.common.context.UserContextHolder;
import com.dumva.common.response.ApiResponse;
import com.dumva.common.response.ResponseCode;
import com.dumva.exam.core.exam.application.ExamDraftService;
import com.dumva.exam.core.exam.application.dto.exam.ExamDraftResponse;
import com.dumva.exam.core.exam.application.dto.exam.ExamDraftSaveCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/exams/draft")
@RequiredArgsConstructor
public class ExamDraftController {

    private final ExamDraftService examDraftService;

    @PostMapping("")
    public ApiResponse<Long> saveDraft(@RequestBody ExamDraftSaveCommand command){

        Long userId = UserContextHolder.getUserId();
        String userName = UserContextHolder.getNickname();
        String userEmail = UserContextHolder.getNickname();

        Long draftId = examDraftService.saveDraft(command, userId, userName, userEmail);
        return ApiResponse.ok(draftId);
    }

    /**
     * 임시저장 조회
     */
    @GetMapping("")
    public ApiResponse<ExamDraftResponse> getDraft() {

        Long userId = UserContextHolder.getUserId();

        ExamDraftResponse response = examDraftService.getDraft(userId);
        return ApiResponse.ok(response);
    }

    /**
     * 임시저장 존재 여부 확인
     */
    @GetMapping("/exists")
    public ApiResponse<Boolean> hasDraft() {

        Long userId = UserContextHolder.getUserId();

        boolean exists = examDraftService.hasDraft(userId);
        return ApiResponse.ok(exists);
    }

    /**
     * 임시저장 삭제
     */
    @DeleteMapping("")
    public ApiResponse<Void> deleteDraft() {

        Long userId = UserContextHolder.getUserId();

        examDraftService.deleteDraft(userId);
        return ApiResponse.of(ResponseCode.OK);
    }
}
