package com.example.practice.dto;

import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

// 시큐리티가 알고 있는 "지금 로그인한 사람"을 그대로 보여 줍니다.
public record MeResponse(String email, List<String> authorities) {

    public static MeResponse from(Authentication authentication) {
        List<String> authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        return new MeResponse(authentication.getName(), authorities);
    }
}
