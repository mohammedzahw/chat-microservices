package com.example.chat_service.group.dto;

import com.example.chat_service.conversation.dto.ConversationDTO;
import com.example.chat_service.common.UserDTO;
import com.example.chat_service.group.models.Group;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class GroupDTO {

    private Long id;
    private String name;
    private String description;
    private String image;
    private Long ownerId;
    private LocalDateTime createdAt;

    private ConversationDTO conversation;

    private List<UserDTO> admins;
    private List<UserDTO> participants;

    public GroupDTO(Group group, ConversationDTO conversation, List<UserDTO> admins, List<UserDTO> participants) {
        this(group, conversation, admins);
        this.participants = participants;
    }

    public GroupDTO(Group group, ConversationDTO conversation, List<UserDTO> admins) {
        this(group, conversation);
        this.admins = admins;
    }

    public GroupDTO(Group group, ConversationDTO conversation) {
        this(group);
        this.conversation = conversation;
    }

    public GroupDTO(Group group) {
        this.id = group.getId();
        this.name = group.getName();
        this.description = group.getDescription();
        this.image = group.getImage();
        this.ownerId = group.getOwnerId();
        this.createdAt = group.getCreatedAt();
    }
}
