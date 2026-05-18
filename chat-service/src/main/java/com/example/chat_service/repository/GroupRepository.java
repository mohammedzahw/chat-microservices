package com.example.chat_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.chat_service.model.Group;

public interface GroupRepository extends JpaRepository<Group, Long> {

}
