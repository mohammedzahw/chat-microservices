package com.example.chat_service.private_chat.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.chat_service.common.Response;
import com.example.chat_service.private_chat.service.PrivateChatService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/private-chats")
@RequiredArgsConstructor
public class PrivateChatController {

    private final PrivateChatService privateChatService;

    /***************************************************************************** */
    @PostMapping("/{receiverId}")
    public Response createPrivateChat(@PathVariable Long receiverId) {
        try {
            return Response.success(privateChatService.createPrivateChat(receiverId));
        } catch (Exception e) {
            return Response.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

}
