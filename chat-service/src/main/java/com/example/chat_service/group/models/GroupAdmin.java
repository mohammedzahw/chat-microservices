package com.example.chat_service.group.models;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "group_admins")
@Getter
@Setter
@NoArgsConstructor
public class GroupAdmin {

    @EmbeddedId
    private GroupAdminId id;

    public GroupAdmin(GroupAdminId id) {
        this.id = id;
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    @MapsId("groupId")
    @JoinColumn(name = "group_id")
    private Group group;

    public GroupAdmin(GroupAdminId id, Group group) {
        this.id = id;
        this.group = group;
    }

    public Long getAdminId() {
        return id.getAdminId();

    }

}
