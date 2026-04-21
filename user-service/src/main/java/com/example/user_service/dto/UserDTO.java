package com.example.user_service.dto;

import java.time.LocalDateTime;

import com.example.user_service.models.User;
import lombok.Data;

@Data

public class UserDTO {

    private Long id;

    private String username;

    private String email;

    private String role;
    private String avatarUrl;
    private String bio;

    private LocalDateTime createdAt;

    public UserDTO(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.role = user.getRole();
        this.avatarUrl = user.getAvatarUrl();
        this.bio = user.getBio();
        this.createdAt = user.getCreatedAt();
    }

}
