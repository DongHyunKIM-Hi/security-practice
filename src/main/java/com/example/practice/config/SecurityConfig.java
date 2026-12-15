package com.example.practice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

// 시큐리티를 어떻게 쓸지 정하는 자리입니다.
// 지금은 비밀번호 도구(PasswordEncoder) 하나만 있습니다. 문제를 풀며 여기에 빈을 하나씩 더합니다.
@Configuration
public class SecurityConfig {

    // 비밀번호를 어떤 방식으로 저장할지 정합니다.
    // 저장값 앞에 {bcrypt} 같은 표시가 붙어서, 나중에 방식을 바꿔도 옛 값을 읽을 수 있습니다.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
