package com.dumva.common.context;

import com.dumva.common.util.JwtClaimsExtractor;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;

public class UserContextInterceptor implements HandlerInterceptor {
    private static final String HEADER_AUTH = "Authorization";
    private static final String BEARER = "Bearer ";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
//        String userId = request.getHeader(HEADER_USER_ID);
//        String userRole = request.getHeader(HEADER_USER_ROLE);
//        String userEmail = request.getHeader(HEADER_USER_EMAIL);
//        String encodedName  = request.getHeader(HEADER_USER_NAME);
//
//        if (userId != null && userRole != null && encodedName != null) {
//            String decodedName = new String(encodedName.getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8);
//            UserContextHolder.set(new UserContext(userId, userRole, userEmail, decodedName));
//        }

        String authHeader = request.getHeader(HEADER_AUTH);

        System.out.println("[authHeader] : " + authHeader);

        if(authHeader != null && authHeader.startsWith(BEARER)){

            String token = authHeader.substring(BEARER.length());

            try{
                Claims claims = JwtClaimsExtractor.decodeWithoutVerify(token);

                Map<String, Object> inner = (Map<String, Object>) claims.get("jwtClaims");

                String id = inner.get("id").toString();
                String role = inner.get("role").toString();
                String email = inner.get("email").toString();
                String name = inner.get("name").toString();


                if (id != null && role != null && name != null)
                        UserContextHolder.set(new UserContext(id, role, email, name));

            } catch(Exception e){
                // 로그인 안 된 상태일 수 있으므로 그대로 실행
            }
        }

        return true; // 계속 진행
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContextHolder.clear(); // 요청 끝나면 정리
    }
}
