package com.example.chat_service.conversation.controller;

import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.chat_service.common.Response;
import com.example.chat_service.conversation.dto.ReadReceiptDTO;
import com.example.chat_service.conversation.dto.SendMessageDTO;
import com.example.chat_service.conversation.service.ConversationService;
import com.example.chat_service.conversation.service.MessageService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final MessageService messageService;
    private final ConversationService conversationService;

    @PostMapping("/{conversationId}/messages")
    public Response send(@PathVariable Long conversationId, @RequestBody SendMessageDTO req) {
        try {

            return Response.success(messageService.sendMessage(req, conversationId));
        } catch (Exception e) {
            return Response.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /***************************************************************************** */
    @GetMapping("/{conversationId}/messages")
    public Response getMessages(
            @PathVariable Long conversationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            return Response.success(messageService.getMessages(conversationId, page, size));
        } catch (Exception e) {
            return Response.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /***************************************************************************** */
    @GetMapping("/{conversationId}")
    public Response getConversation(@PathVariable Long conversationId) {
        try {
            return Response.success(conversationService.getConversation(conversationId));
        } catch (Exception e) {
            return Response.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /***************************************************************************** */
    @GetMapping("")
    public Response getUserConversations() {
        try {
            return Response.success(conversationService.getUserConversations());
            // return Response.success(conversationService.getPrivateConversations());
        } catch (Exception e) {
            return Response.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /***************************************************************************** */
    @PostMapping("/{conversationId}/messages/read")
    public Response markMessagesAsRead(@PathVariable Long conversationId) {
        try {
            return Response.success(messageService.setConversationMessageToRead(conversationId));
            // return Response.success(conversationService.getPrivateConversations());
        } catch (Exception e) {
            return Response.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /******************************************************************* */
    @MessageMapping("/read-receipts")
    public void handleReadReceipt(@Payload ReadReceiptDTO receipt, Principal principal) {
        if (principal != null) {
            Long userId = Long.valueOf(principal.getName());
            messageService.handleReadReceipt(receipt, userId);
        }
    }

    /******************************************************************* */
    @MessageMapping("/delivered-receipts")
    public void handleDeliveredReceipt(@Payload ReadReceiptDTO receipt, Principal principal) {
        if (principal != null) {
            Long userId = Long.valueOf(principal.getName());
            messageService.handleDeliveredReceipt(receipt, userId);
        }
    }
}
