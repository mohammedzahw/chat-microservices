package com.example.chat_service.security;

import java.util.Date;
import java.util.Optional;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.example.chat_service.conversation.dto.LogEvent;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class TokenUtil {

    @Value("${jwt.TOKEN_SECRET}")
    private String TOKEN_SECRET;

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public String getTokenFromRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            kafkaTemplate.send("logs",
                    new LogEvent().info("chat-service", "Token: " + request.getHeader("Authorization")));
            String token = request.getHeader("Authorization");
            kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Token: " + token));
            if (token != null && token.startsWith("Bearer "))
                return token.substring(7);
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "Token not found"));
        }
        kafkaTemplate.send("logs", new LogEvent().error("chat-service", "Token not found"));
        return null;
    }

    /***************************************************************************************/
    public boolean isTokenValid() {
        return isTokenValid(getTokenFromRequest());
    }

    public boolean isTokenValid(String token) {
        try {
            kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Token: " + token));
            if (token == null) {
                kafkaTemplate.send("logs", new LogEvent().error("chat-service", "Token not found"));
                return false;
            }

            return getClaims(token).getExpiration().after(new Date());
        } catch (Exception ex) {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "Invalid token"));
            return false;
        }
    }

    /***************************************************************************************/
    private Claims getClaims(String token) {
        try {
            kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Token: " + token));
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "Token expired"));
            return e.getClaims();
        } catch (Exception ex) {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "Invalid token"));
            throw new RuntimeException(ex.getMessage());
        }
    }

    /********************************************************************************************* */
    public Optional<Long> getUserId() {
        return getUserId(getTokenFromRequest());
    }

    public Optional<Long> getUserId(String token) {
        try {
            kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Token: " + token));
            Claims claims = getClaims(token);
            kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Claims: " + claims));
            String userId = String.valueOf(claims.get("userId", Integer.class));
            kafkaTemplate.send("logs", new LogEvent().info("chat-service", "User ID: " + userId));
            return Optional.of(Long.parseLong(userId));
        } catch (Exception e) {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "Invalid token"));
            return Optional.empty();
        }
    }

    /********************************************************************************************* */

    public String generateToken(String email, String userName, Long userId) {
        kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Generating token for user: " + userId));
        return Jwts.builder()
                .claim("email", email)
                .claim("userName", userName)
                .claim("userId", userId)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000L * 60 * 60 * 1000))
                .signWith(getSigningKey())
                .compact();
    }

    private SecretKey getSigningKey() {
        kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Signing key: " + TOKEN_SECRET));
        return Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(TOKEN_SECRET));
    }
}