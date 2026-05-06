package com.dumva.problem.core.problem.presentation;

import com.dumva.common.response.ApiResponse;
import com.dumva.problem.core.problem.application.ProblemCommonService;
import com.dumva.problem.core.problem.presentation.dto.TagListResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "태그", description = "문제 태그 조회 API")
@RestController
@RequestMapping("/api/v1/problems/tags")
@RequiredArgsConstructor
public class TagController {

    private final ProblemCommonService problemCommonService;

    @Operation(
            summary = "전체 태그 조회",
            description = "시스템에 등록된 모든 태그 이름을 알파벳순으로 반환합니다."
            )
    @GetMapping("")
    public ApiResponse<TagListResponse> getAllTags() {

        TagListResponse tags = problemCommonService.getAllTags();

        return ApiResponse.ok(tags);
    }
}
