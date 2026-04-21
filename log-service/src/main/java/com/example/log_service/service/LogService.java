package com.example.log_service.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.example.log_service.dto.LogEvent;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class LogService {

    @KafkaListener(topics = "logs", groupId = "log-group")
    public void log(LogEvent logEvent) {
        if (logEvent.getLevel().equals("INFO")) {
            log.info("Log received: {}", logEvent);
        } else if (logEvent.getLevel().equals("ERROR")) {
            log.error("Log received: {}", logEvent);
        } else if (logEvent.getLevel().equals("WARN")) {
            log.warn("Log received: {}", logEvent);
        }
    }

}
