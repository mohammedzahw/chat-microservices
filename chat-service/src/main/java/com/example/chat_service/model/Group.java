package com.example.chat_service.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.example.chat_service.dto.UpdateGroupDTO;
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
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "groups")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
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
