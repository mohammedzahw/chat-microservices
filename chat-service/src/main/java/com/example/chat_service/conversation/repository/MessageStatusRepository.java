package com.example.chat_service.conversation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.chat_service.common.Status;
import com.example.chat_service.conversation.models.MessageStatus;

public interface MessageStatusRepository extends JpaRepository<MessageStatus, Long> {

    @Modifying
    @Transactional
    @Query("UPDATE MessageStatus ms SET ms.status = :status WHERE ms.userId = :userId AND ms.status = com.example.chat_service.common.Status.SENT")
    void updateUserMessagesStatus(@Param("userId") Long userId, @Param("status") Status status);

    // make a query to update status of all messages in a conversation to read
    @Modifying
    @Transactional
    @Query("UPDATE MessageStatus ms SET ms.status = :status  WHERE ms.userId = :userId AND ms.status = com.example.chat_service.common.Status.DELIVERED AND ms.message.conversation.id = :conversationId")
    void updateUserMessagesStatus(@Param("userId") Long userId, @Param("conversationId") Long conversationId,
            @Param("status") Status status);

    @Modifying
    @Transactional
    @Query("UPDATE MessageStatus ms SET ms.status = :status WHERE ms.message.id = :messageId")
    void updateMessageStatus(@Param("messageId") Long messageId, @Param("status") Status status);

}
