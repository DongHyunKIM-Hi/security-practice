package com.example.practice.controller;

import com.example.practice.dto.ErrorResponse;
import com.example.practice.dto.LoginRequest;
import com.example.practice.dto.MeResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final SessionAuthenticationStrategy sessionAuthenticationStrategy;

    @PostMapping("/login")
    public MeResponse login(@RequestBody LoginRequest request,
            HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        // 1. 이메일과 비밀번호가 맞는지 시큐리티에게 묻습니다. 틀리면 AuthenticationException 이 납니다.
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        // 2. 로그인 전에 쓰던 세션이 있으면 번호를 새로 뽑습니다. 옛 번호는 여기서 버려집니다.
        sessionAuthenticationStrategy.onAuthentication(authentication, httpRequest, httpResponse);

        // 3. 확인한 결과(누구인지, 어떤 권한이 있는지)를 이번 요청에 담고,
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        // 4. 세션에도 저장합니다. 이 줄을 빼면 다음 요청에서 로그인이 사라집니다.
        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        return MeResponse.from(authentication);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest httpRequest) {
        // 세션을 버리면 거기 담아 둔 신원도 함께 사라집니다.
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
    }

    // 로그인한 사람만 부를 수 있습니다. 설정의 anyRequest().authenticated() 가 막아 줍니다.
    @GetMapping("/me")
    public MeResponse me(Authentication authentication) {
        return MeResponse.from(authentication);
    }

    // 이 컨트롤러 안에서 난 인증 실패(없는 이메일, 틀린 비밀번호)를 401로 바꿉니다.
    // 없는 이메일이든 틀린 비밀번호든 같은 메시지입니다. 어느 쪽이 틀렸는지 알려 주지 않습니다.
    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorResponse loginFailed() {
        return new ErrorResponse("LOGIN_FAILED", "이메일 또는 비밀번호가 맞지 않습니다");
    }
}
