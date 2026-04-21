package com.example.chat_service.private_chat.service;

import java.util.List;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.example.chat_service.conversation.dto.ConversationDTO;
import com.example.chat_service.conversation.dto.LogEvent;
import com.example.chat_service.conversation.models.Conversation;
import com.example.chat_service.conversation.models.ConversationParticipant;
import com.example.chat_service.conversation.models.ConversationParticipantId;
import com.example.chat_service.conversation.repository.ConversationParticipantRepository;
import com.example.chat_service.conversation.repository.ConversationRepository;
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
            Conversation conversation = new Conversation("private");
            List<ConversationParticipant> participants = List.of(
                    new ConversationParticipant(new ConversationParticipantId(conversation.getId(), receiverId)),
                    new ConversationParticipant(new ConversationParticipantId(conversation.getId(), currentUserId)));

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
