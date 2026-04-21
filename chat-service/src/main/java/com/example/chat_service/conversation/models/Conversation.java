package com.example.chat_service.conversation.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@Table(name = "conversation")
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;
    private String type;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String lastMessage;

    @JsonIgnore
    @OneToMany(mappedBy = "conversation", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ConversationParticipant> participants;

    @JsonIgnore
    @OneToMany(mappedBy = "conversation", cascade = CascadeType.REMOVE, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Message> messages;

    public Conversation(String type) {
        this.type = type;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Conversation addParticipants(List<ConversationParticipant> participants) {
        if (this.participants == null) {
            this.participants = new ArrayList<>();
        }
        for (ConversationParticipant participant : participants) {
            participant.setConversation(this);
            this.participants.add(participant);
        }
        return this;
    }
}