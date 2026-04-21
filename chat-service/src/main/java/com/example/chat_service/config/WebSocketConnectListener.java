package com.example.chat_service.config;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;

import com.example.chat_service.conversation.service.MessageService;
import com.example.chat_service.security.TokenUtil;

import lombok.RequiredArgsConstructor;

import java.security.Principal;

@Component
@RequiredArgsConstructor
public class WebSocketConnectListener {
    private final MessageService messageService;

    private final TokenUtil tokenUtil;

    @EventListener
    public void handleConnect(SessionConnectEvent event) {
        StompHeaderAccessor sha = StompHeaderAccessor.wrap(event.getMessage());

        System.out.println("WEBSOCKET CONNECTED");
        System.out.println(sha);

        Long userId = null;
        Principal principal = sha.getUser();

        // Try to get userId from Principal (set by WebSocketConfig interceptor)
        if (principal != null) {
            try {
                userId = Long.valueOf(principal.getName());
            } catch (NumberFormatException e) {
                System.out.println("Principal name is not a valid Long: " + principal.getName());
            }
        }

        // Fallback: Try to get userId from Authorization header directly (if Principal
        // extraction fails)
        if (userId == null) {
            String authToken = sha.getFirstNativeHeader("Authorization");
            if (authToken != null && authToken.startsWith("Bearer ")) {
                String token = authToken.substring(7);

                userId = tokenUtil.getUserId(token).orElse(null);
            }
        }

        if (userId != null) {
            messageService.setUserMessagesToDelivered(userId);
            System.out.println("Authenticated User ID: " + userId);

        } else {
            System.out.println("User is not authenticated");
        }
    }
}