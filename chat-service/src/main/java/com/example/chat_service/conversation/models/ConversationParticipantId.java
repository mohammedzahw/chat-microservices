package com.example.chat_service.conversation.models;

import java.io.Serializable;

import jakarta.persistence.Embeddable;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@NoArgsConstructor
public class ConversationParticipantId implements Serializable {
    private Long conversationId;
    private Long participantId;

    public ConversationParticipantId(Long conversationId, Long participantId) {
        this.conversationId = conversationId;
        this.participantId = participantId;
    }
}
