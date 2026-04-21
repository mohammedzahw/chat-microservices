package com.example.user_service.dto;

import lombok.Data;

@Data
public class UpdateProfileRequestDTO {
    private String username;
    private String avatarUrl;
    private String bio;
}
