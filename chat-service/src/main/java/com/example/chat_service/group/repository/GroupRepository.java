package com.example.chat_service.group.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.chat_service.group.models.Group;

public interface GroupRepository extends JpaRepository<Group, Long> {

}
