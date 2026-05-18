package com.example.chat_service.dto;

import lombok.Data;

@Data
public class UpdateGroupDTO {
    private String name;
    private String description;
    private String image;
}
