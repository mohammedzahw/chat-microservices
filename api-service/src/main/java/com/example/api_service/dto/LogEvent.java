package com.example.api_service.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LogEvent {
    private String service;
    private String level;
    private String message;
    private String timestamp;

    public LogEvent info(String service, String message) {
        this.timestamp = java.time.LocalDateTime.now().toString();
        this.service = service;
        this.level = "INFO";
        this.message = message;
        return this;
    }

    public LogEvent error(String service, String message) {
        this.timestamp = java.time.LocalDateTime.now().toString();
        this.service = service;
        this.level = "ERROR";
        this.message = message;
        return this;
    }
}
