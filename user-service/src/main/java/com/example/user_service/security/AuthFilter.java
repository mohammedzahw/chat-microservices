package com.example.user_service.security;

import java.io.IOException;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.user_service.dto.LogEvent;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@SuppressWarnings("null")
@Slf4j
@Component
public class AuthFilter extends OncePerRequestFilter {
    

    @Value("${auth.header}")
    private String TOKEN_HEADER;

    private final TokenUtil tokenUtil;
    @Autowired
    private  KafkaTemplate<String, Object> kafkaTemplate;

    public AuthFilter(TokenUtil tokenUtil) {
        this.tokenUtil = tokenUtil;
    }

    /***************************************************************************************************** */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        kafkaTemplate.send("logs", new LogEvent().info("user-service", "Path: " + path));
        return path.startsWith("/api/v1/auth")
                || path.startsWith("/public/users")
                || path.startsWith("/ws");
    }

    /***************************************************************************************************** */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        final String header = request.getHeader(TOKEN_HEADER);
        kafkaTemplate.send("logs", new LogEvent().info("user-service", "Header: " + header));

        if (header == null || !header.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Missing token");
            kafkaTemplate.send("logs", new LogEvent().error("user-service", "Missing token"));
            return;
        }

        String token = header.substring(7);
        kafkaTemplate.send("logs", new LogEvent().info("user-service", "Token: " + token));

        if (!tokenUtil.isTokenValid()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Invalid token");
            kafkaTemplate.send("logs", new LogEvent().error("user-service", "Invalid token"));
            return;
        }

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(token, null,
                Collections.emptyList());
        kafkaTemplate.send("logs", new LogEvent().info("user-service", "Authentication: " + authentication));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        kafkaTemplate.send("logs", new LogEvent().info("user-service", "Authentication set successfully"));
        filterChain.doFilter(request, response);
    }
}
