package com.example.chat_service.model.Embeddable;

import java.io.Serializable;

import jakarta.persistence.Embeddable;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@NoArgsConstructor
public class GroupAdminId implements Serializable {
    private Long groupId;
    private Long adminId;

    public GroupAdminId(Long groupId, Long adminId) {
        this.groupId = groupId;
        this.adminId = adminId;
    }
}
