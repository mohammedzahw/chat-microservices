package com.example.user_service.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LogEvent {
    private String service;
    private String message;
    private String level;
    private String timestamp;

    public LogEvent error(String service, String message) {
        this.service = service;
        this.message = message;
        this.level = "ERROR";
        this.timestamp = LocalDateTime.now().toString();
        return this;
    }

    public LogEvent info(String service, String message) {
        this.service = service;
        this.message = message;
        this.level = "INFO";
        this.timestamp = LocalDateTime.now().toString();
        return this;
    }

    public LogEvent warn(String service, String message) {
        this.service = service;
        this.message = message;
        this.level = "WARN";
        this.timestamp = LocalDateTime.now().toString();
        return this;
    }
}
