package com.example.log_service.dto;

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
}
