package com.example.chat_service.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.example.chat_service.dto.ConversationDTO;
import com.example.chat_service.dto.LogEvent;
import com.example.chat_service.model.Conversation;
import com.example.chat_service.model.ConversationParticipant;
import com.example.chat_service.model.Embeddable.ConversationParticipantId;
import com.example.chat_service.repository.ConversationRepository;
import com.example.chat_service.security.TokenUtil;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PrivateChatService {

    private final ConversationRepository conversationRepository;
    private final TokenUtil tokenUtil;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public ConversationDTO createPrivateChat(Long receiverId) {
        try {
            Long currentUserId = tokenUtil.getUserId().orElseThrow(() -> {
                kafkaTemplate.send("logs", new LogEvent().error("chat-service", "User not found"));
                return new RuntimeException("User not found");
            });
            Conversation conversation = Conversation.builder()
                    .type("private")
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            List<ConversationParticipant> participants = List.of(
                    ConversationParticipant.builder()
                            .id(new ConversationParticipantId(conversation.getId(), receiverId))
                            .build(),
                    ConversationParticipant.builder()
                            .id(new ConversationParticipantId(conversation.getId(), currentUserId))
                            .build());

            conversation.addParticipants(participants);
            conversationRepository.save(conversation);
            kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Participants saved successfully"));
            return new ConversationDTO(conversation);
        } catch (Exception e) {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", e.getMessage()));
            throw new RuntimeException("Error creating conversation");
        }

    }

}
