package com.dumva.identityadmin.core.auth.presentation;

import com.dumva.common.response.ApiResponse;
import com.dumva.identityadmin.core.auth.application.AuthBatchService;
import com.dumva.identityadmin.core.auth.presentation.request.CandidateBatchRegisterRequest;
import com.dumva.identityadmin.core.auth.presentation.response.CandidateBatchRegisterResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Auth-Batch", description = "candidate 계정 생성 API")
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthBatchController {
    private final AuthBatchService authBatchService;

    @Operation(
            summary = "Candidate 계정 생성",
            description = """
                    시험 응시자(Candidate)의 정보를 대량으로 받아 계정을 일괄 생성합니다.
                    
                    - `examId` : 시험 ID  
                    - `candidates` : Candidate 정보 목록  
                      (수험번호와 임시 비밀번호를 생성)  
                    - 생성된 계정은 이메일로 수험번호와 임시 비밀번호를 발송합니다.
                    """
    )
    @PostMapping("/batch/candidates")
    public ApiResponse<?> registerCandidatesInBulk(@RequestBody CandidateBatchRegisterRequest request){

        CandidateBatchRegisterResponse response = CandidateBatchRegisterResponse.from(authBatchService.signupCandidatesInBulk(request.toCommand()));
        return ApiResponse.ok(response);
    }
}
