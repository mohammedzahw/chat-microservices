package com.example.chat_service.conversation.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReadReceiptDTO {
    private Long messageId;
    private Long conversationId;
    private Long userId;
    private LocalDateTime timestamp;
}
