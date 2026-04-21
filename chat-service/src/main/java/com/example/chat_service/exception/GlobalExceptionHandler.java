package com.example.chat_service.exception;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private HttpHeaders jsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    // 🔴 Handle specific exception
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> handleRuntime(RuntimeException ex) {
        return new ResponseEntity<>(
                new ErrorResponse("BAD_REQUEST", ex.getMessage()),
                jsonHeaders(),
                HttpStatus.BAD_REQUEST);
    }

    // 🔴 Handle all exceptions (fallback)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleAll(Exception ex) {
        return new ResponseEntity<>(
                new ErrorResponse("ERROR", "Something went wrong"),
                jsonHeaders(),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

// kafka-console-consumer.sh--topic messages--from-beginning--bootstrap-server
// localhost:9092