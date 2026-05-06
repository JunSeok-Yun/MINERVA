package com.dumva.identityadmin.core.auth.application;

import com.dumva.identityadmin.core.auth.application.command.*;
import com.dumva.identityadmin.core.auth.application.result.CandidateLoginResult;
import com.dumva.identityadmin.core.auth.application.result.LoginResult;
import com.dumva.identityadmin.core.auth.application.dto.oauth.GoogleUserInfo;
import com.dumva.identityadmin.core.user.application.UserService;
import com.dumva.identityadmin.core.auth.application.result.CompanySignupResult;
import com.dumva.identityadmin.core.user.domain.dto.CandidateUserDto;
import com.dumva.identityadmin.core.user.domain.dto.CompanyUserDto;
import com.dumva.identityadmin.core.user.domain.entity.Users;
import com.dumva.identityadmin.core.user.domain.dto.UserDto;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    private final OAuthService oauthService;
    private final UserService userService;
    private final JwtProvider jwtProvider;

    public LoginResult googleOAuthLogin(LoginCommand command) {
        log.info("[Login] Google OAuth 로그인 시작, code={} origin={}", command.code(), command.origin());

        // 1. oauth 인증 결과
        GoogleUserInfo userInfo = oauthService.loginWithGoogle(command.code(), command.origin());

        // 2. 새로운 사용자면 데이터베이스에 저장
        UserDto user = userService.getUser(userInfo.email())
                .orElseGet(() -> {
                    Users newUser = Users.createLearnerOf(userInfo.email(), userInfo.name());
                    log.info("[Login] 신규 사용자 생성: email={}, id={}", newUser.getLearnerProfile().getEmail(), newUser.getId());
                    userService.saveUser(newUser);
                    return UserDto.from(newUser);
                });

        // 3. jwt 발급
        String accessToken = jwtProvider.issueTokens(user.id(), user.name(),userInfo.email(), user.role());

        log.info("[Login] JWT 발급 완료: userId={}, role={}", user.id(), user.role());
        log.debug("[Login] AccessToken 일부: {}", accessToken.substring(0, Math.min(10, accessToken.length())) + "...");

        return LoginResult.from(accessToken, accessToken, user);
    }

    public LoginResult companyUserLogin(CompanyLoginCommand command) {

        CompanyUserDto user = userService.getCompanyUser(command);

        String accessToken = jwtProvider.issueTokens(
                user.id(),
                user.name(),
                user.email(),
                user.role()
        );

        return LoginResult.from(accessToken, accessToken, user);
    }

    @Transactional
    public CompanySignupResult companyUserSignup(CompanySignupCommand command) {
        userService.saveCompanyUser(command);

        return CompanySignupResult.success();
    }

    public CandidateLoginResult candidateUserLogin(CandidateLoginCommand command) {
        CandidateUserDto user = userService.getCandidateUser(command);

        String accessToken = jwtProvider.issueTokens(
                user.id(),
                user.name(),
                user.email(),
                user.role()
        );

        return CandidateLoginResult.from(accessToken, accessToken, user);
    }
}
