package com.example.chat_service.service;

import com.example.chat_service.dto.LogEvent;
import com.example.chat_service.dto.MessageDTO;
import com.example.chat_service.dto.ReadReceiptDTO;
import com.example.chat_service.dto.SendMessageDTO;
import com.example.chat_service.model.Conversation;
import com.example.chat_service.model.ConversationParticipant;
import com.example.chat_service.model.Message;
import com.example.chat_service.model.MessageStatus;
import com.example.chat_service.repository.ConversationParticipantRepository;
import com.example.chat_service.repository.ConversationRepository;
import com.example.chat_service.repository.MessageRepository;
import com.example.chat_service.repository.MessageStatusRepository;
import com.example.chat_service.security.TokenUtil;

import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.example.chat_service.common.Status;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MessageService {
    private final MessageStatusRepository messageStatusRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepo;
    private final SimpMessagingTemplate messagingTemplate;
    private final TokenUtil tokenUtil;
    private final ConversationParticipantRepository conversationParticipantRepository;

    /************************************************************************************************* */
    @SuppressWarnings("null")
    @Transactional
    public Message sendMessage(SendMessageDTO req, Long conversationId) {
        // Check if message is valid
        if (req.getContent() == null || req.getContent().isEmpty()) {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "Invalid message"));
            throw new RuntimeException("Invalid message");
        }

        Long loggedinUserId = tokenUtil.getUserId().orElseThrow(() -> {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "User not found"));
            return new RuntimeException("user Not found");
        });

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> {
                    kafkaTemplate.send("logs", new LogEvent().error("chat-service", "Conversation not found"));
                    return new RuntimeException("Conversation not found");
                });

        // check if user is participant
        if (!checkUserInConversation(loggedinUserId, conversationId)) {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "User is not a participant"));
            throw new RuntimeException("User is not a participant");
        }
        Message msg = Message.builder()
                .content(req.getContent())
                .conversation(conversation)
                .status(MessageStatus.builder().status(Status.SENT).build())
                .senderId(loggedinUserId)
                .build();
        Message saved = messageRepo.save(msg);
        conversation.setLastMessage(req.getContent());
        conversation.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conversation);
        kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Message sent successfully"));
        incrementNumberOfUnReadMessage(conversation);
        sendToAllParticipants(saved, conversation.getParticipants());

        return saved;
    }

    /* Increment number of unread messages for all participants except the sender */
    void incrementNumberOfUnReadMessage(Conversation conversation) {
        conversation.getParticipants().stream()
                .forEach(participant -> {
                    if (participant.getParticipantId() != tokenUtil.getUserId().get()) {
                        participant.incrementNumberOfUnReadMessage();
                    }
                });
        conversationRepository.save(conversation);
    }

    /* Send message to all participants */
    void sendToAllParticipants(Message message, List<ConversationParticipant> participants) {
        List<Long> participantsIds = participants.stream()
                .map(ConversationParticipant::getParticipantId)
                .collect(Collectors.toList());
        participantsIds.forEach(participant -> {
            messagingTemplate.convertAndSend("/topic/messages/" + participant,
                    new MessageDTO(message, Status.SENT));
        });
    }

    /* Check if user is participant in conversation */
    @SuppressWarnings("null")
    Boolean checkUserInConversation(Long userId, Long conversationId) {
        return conversationRepository.findById(conversationId).get().getParticipants().stream()
                .map(ConversationParticipant::getParticipantId)
                .collect(Collectors.toList()).contains(userId);
    }

    /************************************************************************************************* */
    public List<MessageDTO> getMessages(Long conversationId, int page, int size) {
        if (conversationId == null) {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "Conversation ID is required"));
            throw new RuntimeException("Conversation ID is required");
        }
        Pageable pageable = PageRequest.of(page, size);
        List<MessageDTO> messages = messageRepo.findByConversationId(conversationId, pageable).getContent().stream()
                .map(MessageDTO::new).collect(Collectors.toList());
        kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Messages fetched successfully"));
        return messages;
    }

    /************************************************************************************************* */
    public String setUserMessagesToDelivered(Long userId) {
        messageStatusRepository.updateUserMessagesStatus(userId, Status.DELIVERED);
        return "Messages delivered successfully";
    }

    /**********************************************************************/
    public String setConversationMessageToRead(Long conversationId) {
        Long userId = tokenUtil.getUserId().orElseThrow(
                () -> {
                    kafkaTemplate.send("logs", new LogEvent().warn("chat-service", "user Not Found"));
                    return new RuntimeException("User not found");
                });
        messageStatusRepository.updateUserMessagesStatus(userId, conversationId, Status.READ);
        conversationParticipantRepository.clearConversationUnreadMessages(userId, conversationId);
        return "Messages read Successfuly";
    }

    /**********************************************************************/
    public void handleReadReceipt(ReadReceiptDTO receipt, Long userId) {
        @SuppressWarnings("null")
        Conversation conversation = conversationRepository.findById(receipt.getConversationId()).orElseThrow(
                () -> {
                    kafkaTemplate.send("logs", new LogEvent().warn("chat-service", "Conversation not found"));
                    return new RuntimeException("Conversation not found");
                });

        messageStatusRepository.updateMessageStatus(receipt.getMessageId(), Status.READ);
        conversationParticipantRepository.clearConversationUnreadMessages(userId, receipt.getConversationId());
        conversation.getParticipants().stream()
                .forEach(participant -> {
                    if (participant.getParticipantId() != userId) {
                        messagingTemplate.convertAndSend("/topic/read-receipts/" + participant.getParticipantId(),
                                new ReadReceiptDTO(receipt.getMessageId(), receipt.getConversationId(), userId,
                                        LocalDateTime.now()));
                    }
                });

    }

    /**********************************************************************/
    public void handleDeliveredReceipt(ReadReceiptDTO receipt, Long userId) {
        @SuppressWarnings("null")
        Conversation conversation = conversationRepository.findById(receipt.getConversationId()).orElseThrow(
                () -> {
                    kafkaTemplate.send("logs", new LogEvent().warn("chat-service", "Conversation not found"));
                    return new RuntimeException("Conversation not found");
                });

        messageStatusRepository.updateMessageStatus(receipt.getMessageId(), Status.DELIVERED);
        conversation.getParticipants().stream()
                .forEach(participant -> {
                    if (participant.getParticipantId() != userId) {
                        messagingTemplate.convertAndSend("/topic/delivered-receipts/" + participant.getParticipantId(),
                                new ReadReceiptDTO(receipt.getMessageId(), receipt.getConversationId(), userId,
                                        LocalDateTime.now()));
                    }
                });

    }

}
