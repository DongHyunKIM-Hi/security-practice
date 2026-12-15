package com.example.practice.config;

import com.example.practice.security.JsonAccessDeniedHandler;
import com.example.practice.security.JsonAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

// 시큐리티를 어떻게 쓸지 정하는 자리입니다.
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JsonAuthenticationEntryPoint authenticationEntryPoint;
    private final JsonAccessDeniedHandler accessDeniedHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 이 실습은 인증·인가만 보려고 CSRF 보호를 끕니다. Postman으로 CSRF 토큰 없이 바로 보내기 위해서입니다.
                // 세션 쿠키로 로그인하는 브라우저 서비스라면 〈기억에는 빈틈이 따라옵니다〉에서 다룬 대로 켭니다.
                .csrf(csrf -> csrf.disable())
                // 위에서부터 차례로 맞춰 보고, 처음 맞은 규칙 하나만 씁니다.
                .authorizeHttpRequests(auth -> auth
                        // 로그인·로그아웃은 신원이 없어도 부를 수 있어야 합니다.
                        .requestMatchers("/api/auth/login", "/api/auth/logout").permitAll()
                        // 공지 목록은 누구나 봅니다.
                        .requestMatchers(HttpMethod.GET, "/api/notices").permitAll()
                        // 공지 쓰기·지우기는 관리자만 합니다. hasRole("ADMIN") 은 권한 ROLE_ADMIN 을 봅니다.
                        .requestMatchers(HttpMethod.POST, "/api/notices").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/notices/*").hasRole("ADMIN")
                        // 스프링이 오류 응답을 만들 때 거치는 경로입니다.
                        // 막아 두면, 로그인하지 않은 요청에서 난 오류(본문 JSON이 틀려 난 400 같은)가 원래 코드 대신 401·403으로 바뀌어 보입니다.
                        .requestMatchers("/error").permitAll()
                        // 나머지(내 정보 보기)는 로그인만 하면 됩니다.
                        .anyRequest().authenticated())
                // 막혔을 때 무엇을 돌려줄지 정합니다. 안 주면 둘 다 403이 됩니다.
                .exceptionHandling(handling -> handling
                        // 신원이 없을 때(로그인 안 함) → 401
                        .authenticationEntryPoint(authenticationEntryPoint)
                        // 신원은 있는데 권한이 모자랄 때 → 403
                        .accessDeniedHandler(accessDeniedHandler));
        return http.build();
    }

    // 비밀번호를 어떤 방식으로 저장할지 정합니다.
    // 저장값 앞에 {bcrypt} 같은 표시가 붙어서, 나중에 방식을 바꿔도 옛 값을 읽을 수 있습니다.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    // 로그인할 때 "이 이메일과 비밀번호가 맞는가"를 물어볼 상대입니다.
    // 안에서 MemberUserDetailsService 로 회원을 찾고, PasswordEncoder 로 비밀번호를 비교합니다.
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    // 확인한 신원(SecurityContext)을 세션에 넣는 쪽입니다. 다음 요청에서는 시큐리티가 같은 자리에서 꺼냅니다.
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    // 로그인에 성공하면 세션 번호를 새로 뽑습니다(세션 고정 방어).
    // 로그인 전에 쓰던 번호(남이 미리 심어 둔 것일 수 있습니다)를 로그인 뒤에도 쓰지 않게 합니다.
    @Bean
    public SessionAuthenticationStrategy sessionAuthenticationStrategy() {
        return new ChangeSessionIdAuthenticationStrategy();
    }
}
