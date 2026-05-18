package com.example.chat_service.model;

import com.example.chat_service.model.Embeddable.ConversationParticipantId;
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
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Table(name = "conversation_participant")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConversationParticipant {
    @EmbeddedId
    private ConversationParticipantId id;
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("conversationId")
    @JoinColumn(name = "conversation_id")
    private Conversation conversation;

    private Integer numberOfUnReadMessage;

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
