package com.example.api_service.security;

import java.io.IOException;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.api_service.dto.LogEvent;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@SuppressWarnings("null")
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthFilter extends OncePerRequestFilter {

    @Value("${auth.header}")
    private String TOKEN_HEADER;

    private final KafkaTemplate<String, Object> kafkaTemplate;

    private final TokenUtil tokenUtil;

    public AuthFilter(TokenUtil tokenUtil, KafkaTemplate<String, Object> kafkaTemplate) {
        this.tokenUtil = tokenUtil;
        this.kafkaTemplate = kafkaTemplate;
    }

    /***************************************************************************************************** */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();

        kafkaTemplate.send("logs", new LogEvent().info("api-service", "Path: " + path));
        return path.startsWith("/api/v1/auth")
                || path.startsWith("/public/users")
                || path.startsWith("/public/conversations")
                || path.startsWith("/ws")
                || path.startsWith("/actuator");
    }

    /***************************************************************************************************** */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        final String header = request.getHeader(TOKEN_HEADER);
        kafkaTemplate.send("logs", new LogEvent().info("api-service", "Header: " + header));

        if (header == null || !header.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Missing token");
            kafkaTemplate.send("logs", new LogEvent().error("api-service", "Missing token"));
            return;
        }

        String token = header.substring(7);
        kafkaTemplate.send("logs", new LogEvent().info("api-service", "Token: " + token));

        if (!tokenUtil.isTokenValid()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Invalid token");
            kafkaTemplate.send("logs", new LogEvent().error("api-service", "Invalid token"));
            return;
        }

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(token, null,
                Collections.emptyList());
        kafkaTemplate.send("logs", new LogEvent().info("api-service", "Authentication: " + authentication));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        kafkaTemplate.send("logs", new LogEvent().info("api-service", "Authentication set"));

        filterChain.doFilter(request, response);
    }

}
