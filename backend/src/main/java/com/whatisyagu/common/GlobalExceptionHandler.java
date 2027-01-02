package com.whatisyagu.common;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** 모든 API의 에러를 공통 형식으로 바꾼다. 500은 같은 traceId를 서버 로그에 남긴다 (principles 3.8). */
@RestControllerAdvice
class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ApiException.class)
    ResponseEntity<ErrorResponse> handleApi(ApiException e) {
        return body(e.status(), e.code(), e.getMessage());
    }

    /** 숫자가 아닌 시즌 같은 형식 오류. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return handleApi(ApiException.badRequest());
    }

    /** 본문이 없거나, JSON이 아니거나, 칸의 형식이 다르다. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException e) {
        return handleApi(ApiException.badRequest());
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorResponse> handleOthers(Exception e) {
        // 없는 주소, 허용하지 않는 메서드처럼 Spring이 상태 코드를 이미 정한 오류는 그 상태를 쓴다
        if (e instanceof org.springframework.web.ErrorResponse known) {
            HttpStatusCode status = known.getStatusCode();
            if (status.value() == 404) {
                return handleApi(ApiException.notFound());
            }
            if (status.is4xxClientError()) {
                return handleApi(ApiException.badRequest());
            }
        }
        String traceId = newTraceId();
        log.error("처리 중 오류 traceId={}", traceId, e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("INTERNAL_ERROR", "잠시 뒤에 다시 시도해 주세요", traceId));
    }

    private ResponseEntity<ErrorResponse> body(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(new ErrorResponse(code, message, newTraceId()));
    }

    private static String newTraceId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }
}
