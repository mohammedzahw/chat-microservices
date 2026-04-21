package com.example.chat_service.conversation.dto;

import java.time.LocalDateTime;

import com.example.chat_service.conversation.models.Message;

import com.example.chat_service.common.Status;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageDTO {

    private Long id;
    private Long senderId;
    private String content;
    private LocalDateTime createdAt;
    private Long conversationId;

    private Status status;
    private LocalDateTime statusTime;

    public MessageDTO(Message message, Status status) {
        this(message);
        this.status = status;
        this.statusTime = LocalDateTime.now();
    }

    public MessageDTO(Message message) {
        this.id = message.getId();
        this.senderId = message.getSenderId();
        this.content = message.getContent();
        this.createdAt = message.getCreatedAt();
        if (message.getConversation() != null) {
            this.conversationId = message.getConversation().getId();
        }
    }
}
