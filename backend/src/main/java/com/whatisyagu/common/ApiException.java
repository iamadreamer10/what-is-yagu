package com.whatisyagu.common;

import org.springframework.http.HttpStatus;

/** 공통 에러 응답으로 바뀌는 예외 (docs/design/api.md). */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    private ApiException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public static ApiException notFound() {
        return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "찾을 수 없어요");
    }

    public static ApiException badRequest() {
        return new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "값이 잘못됐어요");
    }

    public HttpStatus status() {
        return status;
    }

    public String code() {
        return code;
    }
}
