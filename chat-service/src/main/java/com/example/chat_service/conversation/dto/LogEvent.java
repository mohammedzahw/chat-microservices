package com.example.chat_service.conversation.dto;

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
        return new LogEvent(service, "INFO", message);
    }

    public LogEvent error(String service, String message) {
        return new LogEvent(service, "ERROR", message);
    }

    public LogEvent warn(String service, String message) {
        return new LogEvent(service, "WARN", message);
    }

    public LogEvent debug(String service, String message) {
        return new LogEvent(service, "DEBUG", message);
    }

    public LogEvent(String service, String level, String message) {
        this.service = service;
        this.level = level;
        this.message = message;
        this.timestamp = java.time.LocalDateTime.now().toString();
    }
}
