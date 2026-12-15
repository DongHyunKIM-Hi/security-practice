package com.example.practice.security;

import com.example.practice.domain.Member;
import com.example.practice.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// 이메일로 회원을 찾아 시큐리티가 아는 모양(UserDetails)으로 바꿔 줍니다.
// 비밀번호 비교는 여기서 하지 않습니다. 시큐리티가 합니다.
@Service
@RequiredArgsConstructor
public class MemberUserDetailsService implements UserDetailsService {

    private final MemberRepository memberRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Member member = memberRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("회원을 찾을 수 없습니다"));

        // User 는 시큐리티가 준비해 둔 UserDetails 구현입니다. 이메일·비밀번호·권한만 담으면 되므로 따로 클래스를 만들지 않습니다.
        // roles("USER") 는 권한 ROLE_USER 가 됩니다. 설정의 hasRole("ADMIN") 은 ROLE_ADMIN 을 봅니다.
        return User.withUsername(member.getEmail())
                .password(member.getPassword())
                .roles(member.getRole().name())
                .build();
    }
}
