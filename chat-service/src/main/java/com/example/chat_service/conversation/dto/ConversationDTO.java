package com.example.chat_service.conversation.dto;

import com.example.chat_service.common.UserDTO;

import java.time.LocalDateTime;
import java.util.List;

import com.example.chat_service.conversation.models.Conversation;

import lombok.Data;

@Data
public class ConversationDTO {

    private Long id;
    private String type;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<UserDTO> participants;
    private String lastMessage;

    public ConversationDTO(Conversation conversation, List<UserDTO> participants) {
        this(conversation);
        this.participants = participants;
    }

    public ConversationDTO(Conversation conversation) {
        this.id = conversation.getId();
        this.type = conversation.getType();
        this.createdAt = conversation.getCreatedAt();
        this.updatedAt = conversation.getUpdatedAt();
        this.lastMessage = conversation.getLastMessage();
    }
}
