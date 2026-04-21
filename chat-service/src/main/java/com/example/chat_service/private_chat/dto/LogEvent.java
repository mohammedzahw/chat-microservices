package com.example.chat_service.private_chat.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class LogEvent {
    private String service;
    private String level;
    private String message;
    private String timestamp;

    public LogEvent info(String service, String message) {
        this.service = service;
        this.level = "INFO";
        this.message = message;
        this.timestamp = java.time.LocalDateTime.now().toString();
        return this;
    }

    public LogEvent error(String service, String message) {
        this.service = service;
        this.level = "ERROR";
        this.message = message;
        this.timestamp = java.time.LocalDateTime.now().toString();
        return this;
    }
}
