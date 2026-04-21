package com.example.user_service.dto;

import lombok.Data;

@Data
public class RegisterRequestDTO {
    private String username;
    private String email;
    private String password;
    private String avatarUrl;
    private String bio;

}