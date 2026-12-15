package com.example.practice.controller;

import com.example.practice.domain.Notice;
import com.example.practice.dto.NoticeRequest;
import com.example.practice.dto.NoticeResponse;
import com.example.practice.repository.NoticeRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// 누가 부를 수 있는지는 이 클래스가 아니라 SecurityConfig 가 정합니다.
// 그래서 이 컨트롤러에는 로그인·권한을 따지는 코드가 한 줄도 없습니다.
@RestController
@RequestMapping("/api/notices")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeRepository noticeRepository;

    @GetMapping
    public List<NoticeResponse> list() {
        return noticeRepository.findAll().stream()
                .map(NoticeResponse::from)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NoticeResponse create(@RequestBody NoticeRequest request) {
        Notice notice = noticeRepository.save(new Notice(request.title(), request.content()));
        return NoticeResponse.from(notice);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        noticeRepository.deleteById(id);
    }
}
