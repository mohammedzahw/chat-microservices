package com.example.chat_service.config;

import com.example.chat_service.conversation.dto.LogEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.lang.NonNull;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import com.example.chat_service.security.TokenUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;

@Slf4j
@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final TokenUtil tokenUtil;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public void registerStompEndpoints(@NonNull StompEndpointRegistry registry) {
        registry.addEndpoint("/ws").setAllowedOriginPatterns("*").withSockJS();
    }

    @Override
    public void configureMessageBroker(@NonNull MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void configureClientInboundChannel(@NonNull ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(@NonNull Message<?> message, @NonNull MessageChannel channel) {
                StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

                if (accessor == null)
                    return message;

                // ── CONNECT: authenticate and set principal ──────────────────────────
                if (StompCommand.CONNECT.equals(accessor.getCommand())) {
                    String authToken = accessor.getFirstNativeHeader("Authorization");
                    if (authToken != null && authToken.startsWith("Bearer ")) {
                        String token = authToken.substring(7);
                        if (tokenUtil.isTokenValid(token)) {
                            Long userId = tokenUtil.getUserId(token).orElse(null);
                            if (userId != null) {
                                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                                        userId.toString(), null, Collections.emptyList());
                                accessor.setUser(auth);
                            }
                        }
                    }
                }

                if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
                    String destination = accessor.getDestination();

                    if (destination != null && destination.startsWith("/topic/messages/")) {
                        Long logedInUserId = getPrincipalId(accessor);

                        if (logedInUserId == null) {
                            kafkaTemplate.send("logs", new LogEvent().warn("chat-service",
                                    "Unauthenticated SUBSCRIBE attempt to " + destination));
                            return null;
                        }

                        try {
                            String[] parts = destination.split("/");
                            Long userId = Long.parseLong(parts[parts.length - 1]);

                            if (!logedInUserId.equals(userId)) {
                                kafkaTemplate.send("logs",
                                        new LogEvent().warn("chat-service", "Unauthorized SUBSCRIBE attempt to "
                                                + destination + " by user " + logedInUserId));
                                return null;
                            }
                            kafkaTemplate.send("logs", new LogEvent().info("chat-service",
                                    "User " + logedInUserId + " subscribed to personal topic"));

                        } catch (NumberFormatException e) {
                            kafkaTemplate.send("logs", new LogEvent().error("chat-service",
                                    "Invalid userId in destination: " + destination));
                            return null;
                        }
                    }
                }

                return message;
            }
        });
    }

    /** Extracts the authenticated userId from the STOMP principal. */
    private Long getPrincipalId(StompHeaderAccessor accessor) {
        java.security.Principal user = accessor.getUser();
        if (user != null) {
            try {
                return Long.valueOf(user.getName());
            } catch (NumberFormatException ignored) {
            }
        }
        return null;
    }
}