package com.example.chat_service.conversation.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.chat_service.conversation.models.Message;

public interface MessageRepository extends JpaRepository<Message, Long> {
    Page<Message> findByConversationId(Long ConversationId, Pageable pageable);
}