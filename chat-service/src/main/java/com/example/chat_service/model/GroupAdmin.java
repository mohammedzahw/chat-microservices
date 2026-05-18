package com.example.chat_service.model;

import com.example.chat_service.model.Embeddable.GroupAdminId;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "group_admins")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GroupAdmin {

    @EmbeddedId
    private GroupAdminId id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    @MapsId("groupId")
    @JoinColumn(name = "group_id")
    private Group group;

    public Long getAdminId() {
        return id.getAdminId();

    }

}
