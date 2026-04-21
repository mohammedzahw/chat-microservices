package com.example.chat_service.conversation.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.chat_service.conversation.models.ConversationParticipant;
import com.example.chat_service.conversation.models.ConversationParticipantId;

import jakarta.transaction.Transactional;

public interface ConversationParticipantRepository
        extends JpaRepository<ConversationParticipant, ConversationParticipantId> {

    List<ConversationParticipant> findByConversationId(Long convId);

    boolean existsByIdConversationIdAndIdParticipantId(Long conversationId, Long participantId);

    @Modifying
    @Transactional
    @Query("UPDATE ConversationParticipant cp SET cp.numberOfUnReadMessage = 0 WHERE cp.id.participantId = :userId AND cp.id.conversationId = :conversationId")
    void clearConversationUnreadMessages(@Param("userId") Long userId, @Param("conversationId") Long conversationId);

}
