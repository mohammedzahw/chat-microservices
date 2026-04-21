package com.example.chat_service.group.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.example.chat_service.conversation.models.Conversation;
import com.example.chat_service.group.dto.CreateGroupDTO;
import com.example.chat_service.group.dto.UpdateGroupDTO;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "groups")
@Getter
@Setter
@NoArgsConstructor
public class Group {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;
    private String name;
    private String description;
    private String image;
    private Long ownerId;
    private LocalDateTime createdAt;
    @OneToOne(cascade = CascadeType.REMOVE, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "conversation_id")
    private Conversation conversation;

    @JsonIgnore
    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<GroupAdmin> GroupAdmin;

    public Group(CreateGroupDTO req, Long ownerId, Conversation conversation) {
        this.name = req.getName();
        this.description = req.getDescription();
        this.image = req.getImage();
        this.ownerId = ownerId;
        this.createdAt = LocalDateTime.now();
        this.conversation = conversation;
    }

    public void updateGroup(UpdateGroupDTO req) {
        this.name = req.getName() != null ? req.getName() : this.name;
        this.description = req.getDescription() != null ? req.getDescription() : this.description;
        this.image = req.getImage() != null ? req.getImage() : this.image;
    }

    public void addAdmin(GroupAdmin admin) {
        if (this.GroupAdmin == null) {
            this.GroupAdmin = new ArrayList<>();
        }
        admin.setGroup(this);
        this.GroupAdmin.add(admin);
    }
}
