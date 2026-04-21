package com.example.chat_service.conversation.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.chat_service.conversation.models.Conversation;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    @Query("SELECT c FROM Conversation c JOIN c.participants p WHERE c.type = 'private' and p.id.participantId = :userId")
    List<Conversation> findByParticipantId(@Param("userId") Long userId);

}
