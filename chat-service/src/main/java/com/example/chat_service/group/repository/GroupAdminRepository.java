package com.example.chat_service.group.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.chat_service.group.models.GroupAdmin;
import com.example.chat_service.group.models.GroupAdminId;

public interface GroupAdminRepository extends JpaRepository<GroupAdmin, GroupAdminId> {

    List<GroupAdmin> findByGroupId(Long groupId);

}
