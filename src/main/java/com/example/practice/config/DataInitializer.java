package com.example.practice.config;

import com.example.practice.domain.Member;
import com.example.practice.domain.Notice;
import com.example.practice.domain.Role;
import com.example.practice.repository.MemberRepository;
import com.example.practice.repository.NoticeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// 앱을 켤 때마다 새로 만든 테이블에 실습용 계정과 공지를 넣습니다(application.yml 의 ddl-auto: create).
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final MemberRepository memberRepository;
    private final NoticeRepository noticeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // 비밀번호는 그대로 넣지 않고, 로그인 때 비교할 방식과 같은 방식으로 바꿔서 넣습니다.
        memberRepository.save(new Member("user@example.com", passwordEncoder.encode("pass1234"), Role.USER));
        memberRepository.save(new Member("admin@example.com", passwordEncoder.encode("admin1234"), Role.ADMIN));

        noticeRepository.save(new Notice("누구나 읽는 공지", "공지 목록은 로그인하지 않아도 볼 수 있습니다."));
        noticeRepository.save(new Notice("쓰기는 관리자만", "공지 쓰기와 지우기는 관리자 역할이 있어야 합니다."));
    }
}
