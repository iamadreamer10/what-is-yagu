package com.whatisyagu.common;

/** 공통 에러 응답. traceId는 서버 로그와 맞춰 보는 id다. */
public record ErrorResponse(String code, String message, String traceId) {
}
