package com.example.user_service.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.user_service.dto.LogEvent;
import com.example.user_service.dto.LoginRequestDTO;

import com.example.user_service.dto.LoginResponseDTO;

import com.example.user_service.dto.RegisterRequestDTO;

import com.example.user_service.dto.UpdateProfileRequestDTO;
import com.example.user_service.dto.UserDTO;
import com.example.user_service.models.User;
import com.example.user_service.repository.UserRepository;
import com.example.user_service.security.TokenUtil;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Data
@Slf4j
public class UserService {

    private final UserRepository repo;
    private final TokenUtil tokenUtil;
    private final PasswordEncoder encoder;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    /************************************************************** */
    public String register(RegisterRequestDTO req) {
        try {
            if (repo.findByEmail(req.getEmail()).isPresent()) {
                kafkaTemplate.send("logs",
                        new LogEvent().error("user-service", "Email already in use"));
                throw new RuntimeException("Email already in use");
            }

            User user = new User(req.getUsername(), req.getEmail(), encoder.encode(req.getPassword()), "USER",
                    req.getAvatarUrl(),
                    req.getBio());
            user = repo.save(user);

            kafkaTemplate.send("logs", new LogEvent().info("user-service", "User registered successfully"));
            return "User registered";

        } catch (Exception e) {

            kafkaTemplate.send("logs", new LogEvent().error("user-service", "Error registering user"));
            throw new RuntimeException(e.getMessage());
        }

    }

    /************************************************************** */
    public LoginResponseDTO login(LoginRequestDTO req) {
        User user = repo
                .findByEmail(req.getEmail())
                .orElseThrow(() -> {
                    kafkaTemplate.send("logs", new LogEvent().error("user-service", "User not found"));
                    return new RuntimeException("User not found");
                });
        kafkaTemplate.send("logs", new LogEvent().info("user-service", "User found successfully"));

        if (!encoder.matches(req.getPassword(), user.getPassword())) {
            kafkaTemplate.send("logs",
                    new LogEvent().error("user-service", "Invalid password"));
            throw new RuntimeException("Invalid password");
        }

        String token = tokenUtil.generateToken(
                user.getEmail(),
                user.getUsername(),
                user.getId());

        kafkaTemplate.send("logs", new LogEvent().info("user-service", "Token generated successfully"));

        return new LoginResponseDTO(token, new UserDTO(user));
    }

    /************************************************************** */
    public UserDTO getUser(Long id) {
        try {
            User user = repo.findById(id).orElseThrow(() -> {
                kafkaTemplate.send("logs", new LogEvent().error("user-service", "User not found"));
                return new RuntimeException("User not found");
            });
            kafkaTemplate.send("logs", new LogEvent().info("user-service", "User found successfully"));
            return new UserDTO(user);
        } catch (Exception e) {
            kafkaTemplate.send("logs",
                    new LogEvent().error("user-service", "Error getting user"));
            throw new RuntimeException(e.getMessage());
        }
    }

    /************************************************************** */
    public User getUserByEmail(String email) {
        try {
            User user = repo.findByEmail(email).orElseThrow(() -> {
                kafkaTemplate.send("logs", new LogEvent().error("user-service", "User not found"));
                return new RuntimeException("User not found");
            });
            kafkaTemplate.send("logs", new LogEvent().info("user-service", "User found successfully"));
            return user;
        } catch (Exception e) {
            kafkaTemplate.send("logs",
                    new LogEvent().error("user-service", "Error getting user"));
            throw new RuntimeException(e.getMessage());
        }
    }

    /************************************************************** */
    public User updateProfile(UpdateProfileRequestDTO req) {
        try {
            Long userId = tokenUtil.getUserId().orElseThrow(() -> {
                kafkaTemplate.send("logs", new LogEvent().error("user-service", "User not found"));
                return new RuntimeException("User not found");
            });

            User existingUser = repo.findById(userId).orElseThrow(() -> {
                kafkaTemplate.send("logs", new LogEvent().error("user-service", "User not found"));
                return new RuntimeException("User not found");
            });
            existingUser.updateProfile(req);
            kafkaTemplate.send("logs", new LogEvent().info("user-service", "User updated successfully"));
            return repo.save(existingUser);
        } catch (Exception e) {
            kafkaTemplate.send("logs",
                    new LogEvent().error("user-service", "Error updating user"));
            throw new RuntimeException(e.getMessage());
        }
    }

    /************************************************************** */
    public List<UserDTO> getUsersByIds(List<Long> ids) {
        try {
            kafkaTemplate.send("logs", new LogEvent().info("user-service", "UserIds" + ids));
            return repo.findAllById(ids).stream().map(UserDTO::new).collect(Collectors.toList());
        } catch (Exception e) {
            kafkaTemplate.send("logs",
                    new LogEvent().error("user-service", "Error getting users"));
            throw new RuntimeException(e.getMessage());
        }
    }

}