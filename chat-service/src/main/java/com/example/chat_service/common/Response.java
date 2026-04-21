package com.example.chat_service.common;

import org.springframework.http.HttpStatus;

import lombok.Data;

@Data
public class Response {
    private HttpStatus status;
    private Object data;

    public Response(HttpStatus status, Object data) {
        this.status = status;
        this.data = data;
    }

    public static Response success(Object data) {
        return new Response(HttpStatus.OK, data);
    }

    public static Response error(HttpStatus status, Object data) {
        return new Response(status, data);
    }
}
