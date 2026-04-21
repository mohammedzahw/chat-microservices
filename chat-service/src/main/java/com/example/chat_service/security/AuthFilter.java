package com.example.chat_service.security;

import java.io.IOException;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.chat_service.conversation.dto.LogEvent;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@SuppressWarnings("null")
@Slf4j
public class AuthFilter extends OncePerRequestFilter {

    @Value("${auth.header:Authorization}")
    private String TOKEN_HEADER;

    private final TokenUtil tokenUtil;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public AuthFilter(TokenUtil tokenUtil, KafkaTemplate<String, Object> kafkaTemplate) {
        this.tokenUtil = tokenUtil;
        this.kafkaTemplate = kafkaTemplate;
    }

    /***************************************************************************************************** */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/api/v1/auth")
                || path.startsWith("/public/conversations");
    }

    /***************************************************************************************************** */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = null;
        final String header = request.getHeader(TOKEN_HEADER);

        if (header != null && header.startsWith("Bearer ")) {
            token = header.substring(7);
            System.out.println("AuthFilter: Token found in header");
        } else {
            // Fallback for WebSocket handshakes: check query parameter
            token = request.getParameter("token");
            if (token != null) {
                System.out.println("AuthFilter: Token found in query parameter");
            }
        }

        if (token == null) {
            System.out.println("AuthFilter: No token found for request: " + request.getRequestURI());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Missing token");
            kafkaTemplate.send("logs",
                    new LogEvent().error("chat-service", "Missing token for " + request.getRequestURI()));
            return;
        }

        if (!tokenUtil.isTokenValid(token)) {
            System.out.println("AuthFilter: Invalid token for request: " + request.getRequestURI());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Invalid token");
            kafkaTemplate.send("logs",
                    new LogEvent().error("chat-service", "Invalid token for " + request.getRequestURI()));
            return;
        }

        Long userId = tokenUtil.getUserId(token).orElse(null);
        String principalName = (userId != null) ? userId.toString() : "anonymous";

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                principalName, null, Collections.emptyList());

        SecurityContextHolder.getContext().setAuthentication(authentication);
        System.out.println(
                "AuthFilter: Successfully authenticated user " + principalName + " for " + request.getRequestURI());
        kafkaTemplate.send("logs", new LogEvent().info("chat-service",
                "Authentication set for: " + principalName + " on path: " + request.getRequestURI()));
        filterChain.doFilter(request, response);
    }
}
