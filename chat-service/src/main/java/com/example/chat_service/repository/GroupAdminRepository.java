package com.example.chat_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.chat_service.model.GroupAdmin;
import com.example.chat_service.model.Embeddable.GroupAdminId;

public interface GroupAdminRepository extends JpaRepository<GroupAdmin, GroupAdminId> {

    List<GroupAdmin> findByGroupId(Long groupId);

}
