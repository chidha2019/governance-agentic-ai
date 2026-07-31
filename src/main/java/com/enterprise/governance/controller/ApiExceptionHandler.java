package com.enterprise.governance.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    Map<String, Object> handle(Exception e) {
        return Map.of("timestamp", Instant.now(), "error", e.getClass().getSimpleName(), "message", e.getMessage() == null ? "Unexpected error" : e.getMessage());
    }
}
