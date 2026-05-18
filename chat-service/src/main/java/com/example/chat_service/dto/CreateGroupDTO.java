package com.example.chat_service.dto;

import lombok.Data;

@Data
public class CreateGroupDTO {
    private String name;
    private String description;
    private String image;

}
