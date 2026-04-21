package com.example.chat_service.conversation.models;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "conversation_participant")
@Getter
@Setter
@NoArgsConstructor
public class ConversationParticipant {
    @EmbeddedId
    private ConversationParticipantId id;
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("conversationId")
    @JoinColumn(name = "conversation_id")
    private Conversation conversation;

    private Integer numberOfUnReadMessage;

    public ConversationParticipant(ConversationParticipantId id) {
        this.id = id;
        this.numberOfUnReadMessage = 0;
    }

    public ConversationParticipant(ConversationParticipantId id, Conversation conversation) {
        this.id = id;
        this.conversation = conversation;
        this.numberOfUnReadMessage = 0;
    }

    public Long getParticipantId() {
        return this.id.getParticipantId();
    }

    public void incrementNumberOfUnReadMessage() {
        this.numberOfUnReadMessage++;
    }

    public void decrementNumberOfUnReadMessage() {
        this.numberOfUnReadMessage--;
    }

    
}
