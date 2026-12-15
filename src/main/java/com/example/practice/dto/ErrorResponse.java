package com.example.practice.dto;

// 막혔을 때 돌려주는 본문입니다. code 로 무엇에 막혔는지 구별합니다.
public record ErrorResponse(String code, String message) {
}
