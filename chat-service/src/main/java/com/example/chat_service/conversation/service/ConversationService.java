package com.example.chat_service.conversation.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.example.chat_service.client.UserInterface;

import com.example.chat_service.conversation.dto.ConversationDTO;
import com.example.chat_service.conversation.dto.LogEvent;

import com.example.chat_service.conversation.models.Conversation;
import com.example.chat_service.conversation.models.ConversationParticipant;
import com.example.chat_service.conversation.repository.ConversationRepository;
import com.example.chat_service.common.UserDTO;
import com.example.chat_service.security.TokenUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ConversationService {
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ConversationRepository conversationRepository;
    private final UserInterface userInterface;
    private final TokenUtil tokenUtil;

    /************************************************************************************* */
    public ConversationDTO getConversation(Long conversationId) {
        @SuppressWarnings("null")
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));
        List<UserDTO> participants = getMembers(conversation.getParticipants());
        return new ConversationDTO(conversation, participants);

    }

    /************************************************************************************* */
    public List<UserDTO> getMembers(List<ConversationParticipant> conversationParticipant) {
        List<Long> ids = conversationParticipant.stream()
                .map(ConversationParticipant::getParticipantId)
                .collect(Collectors.toList());
        return userInterface.getUsersByIds("Bearer " + tokenUtil.getTokenFromRequest(), ids);
    }

    /************************************************************************************* */
    public List<ConversationDTO> getUserConversations() {
        Long loggedInUserId = tokenUtil.getUserId().orElseThrow(
                () -> {
                    kafkaTemplate.send("logs", new LogEvent().error("chat-service", "User not found"));
                    return new RuntimeException("User not found");
                });

        List<Conversation> conversations = conversationRepository.findByParticipantId(loggedInUserId);
        conversations.sort((c1, c2) -> c2.getUpdatedAt().compareTo(c1.getUpdatedAt()));
        kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Conversations fetched successfully"));
        return conversations.stream().map(ConversationDTO::new).collect(Collectors.toList());
    }

    /************************************************************************************* */
}