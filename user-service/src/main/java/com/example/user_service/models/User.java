package com.example.user_service.models;

import java.time.LocalDateTime;
import com.example.user_service.dto.UpdateProfileRequestDTO;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true)
    private String email;
    @Column(nullable = false)
    private String password;

    private String role;
    private String avatarUrl;
    private String bio;

    private LocalDateTime createdAt;

    public User(String username, String email, String password, String role, String avatarUrl, String bio) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
        this.avatarUrl = avatarUrl;
        this.bio = bio;
        this.createdAt = LocalDateTime.now();
    }

    public User updateProfile(UpdateProfileRequestDTO req) {
        this.username = req.getUsername();
        this.avatarUrl = req.getAvatarUrl();
        this.bio = req.getBio();
        return this;
    }
}