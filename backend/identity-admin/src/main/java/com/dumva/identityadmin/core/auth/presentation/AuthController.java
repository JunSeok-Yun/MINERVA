package com.dumva.identityadmin.core.auth.presentation;

import com.dumva.common.context.UserContextHolder;
import com.dumva.common.response.ApiResponse;
import com.dumva.identityadmin.core.auth.application.AuthService;
import com.dumva.identityadmin.core.auth.application.JwkService;
import com.dumva.identityadmin.core.auth.application.result.CandidateLoginResult;
import com.dumva.identityadmin.core.auth.application.result.JwksResult;
import com.dumva.identityadmin.core.auth.application.result.LoginResult;
import com.dumva.identityadmin.core.auth.presentation.request.*;
import com.dumva.identityadmin.core.auth.presentation.response.*;
import com.dumva.identityadmin.core.auth.application.result.CompanySignupResult;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Auth", description = "사용자 인증 API")
@RestController
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final JwkService jwkService;

    /**
     * oauth를 로컬 환경에서 테스트하기 위한 임시 엔드포인트
     */
//    @Hidden
//    @GetMapping("/login/oauth2/code/google")
//    public String googleCallback(@RequestParam("code") String code, HttpServletRequest request) {
//        LoginRequest loginRequest = new LoginRequest(code);
//        String origin = request.getHeader("Origin");
//        return authService.googleOAuthLogin(request.toCommand(), origin).toString();
//    }

    @Operation(
            summary = "구글 OAuth 로그인",
            description = "authentication code로 로그인, 사용자 정보를 요청합니다."
    )
    @PostMapping("/api/v1/auth/google/oauth")
    public ApiResponse<LoginResponse> googleOAuth(@RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        String origin = request.getHeader("Origin");
        LoginResult result = authService.googleOAuthLogin(loginRequest.toCommandWithOrigin(origin));
        return ApiResponse.ok(LoginResponse.from(result));
    }

    @Operation(
            summary = "회사 계정 회원가입",
            description = "회사 사용자 정보를 입력받아 신규 계정을 생성합니다."
    )
    @PostMapping("/api/v1/auth/company/signup")
    public ApiResponse<CompanySignupResponse> signupCompany(@RequestBody CompanySignupRequest companySignupRequest){
        CompanySignupResult result = authService.companyUserSignup(companySignupRequest.toCommand());
        return ApiResponse.ok(CompanySignupResponse.from(result));
    }

    @Operation(
            summary = "회사 계정 로그인",
            description = "사용자의 email과 password를 통해 검증합니다."
    )
    @PostMapping("/api/v1/auth/company/login")
    public ApiResponse<LoginResponse> loginCompany(@RequestBody CompanyLoginRequest companyLoginRequest){
        LoginResult result = authService.companyUserLogin(companyLoginRequest.toCommend());

        return ApiResponse.ok(LoginResponse.from(result));
    }

    @Operation(
            summary = "시험 응시자 로그인",
            description = "사용자의 응시번호와 "
    )
    @PostMapping("/api/v1/auth/candidate/login")
    public ApiResponse<CandidateLoginResponse> loginCandidate(@RequestBody CandidateLoginRequest request){
        CandidateLoginResult result = authService.candidateUserLogin(request.toCommand());

        return ApiResponse.ok(CandidateLoginResponse.from(result));
    }

    @Hidden
    @PostMapping("/api/v1/auth/debug")
    public ApiResponse<IdConvertTestResponse> debugHeaders(HttpServletRequest request, @RequestBody IdConvertTestRequest idRequest) {
        System.out.println(idRequest.userId()+": "+idRequest.userId().getClass());
        String id = request.getHeader("X-User-Id");
        String role = request.getHeader("X-User-Role");
        String email = request.getHeader("X-User-Email");
        String headers = "X-User-Id: " + id +
                "\nX-User-Role: " + role +
                "\nX-User-Email: " + email;
        String userContext = "UserContext-Id: " + UserContextHolder.getUserId() +
                "\nUserContext-Role: " + UserContextHolder.getUserRole() +
                "\nUserContext-Nickname: " + UserContextHolder.getNickname();
        return ApiResponse.ok(new IdConvertTestResponse(idRequest.userId(), headers+"\n"+userContext));
    }
    /**
     * 게이트웨이와의 키 교환을 위한 엔드포인트
     */
    @Hidden
    @GetMapping("/.well-known/jwks.json")
    public JwksResponse getJwks() {
        JwksResult result = jwkService.getJwks();
        return JwksResponse.from(result);
    }
}
