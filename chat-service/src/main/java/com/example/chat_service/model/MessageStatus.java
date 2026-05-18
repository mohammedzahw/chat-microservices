package com.example.chat_service.model;

import com.example.chat_service.common.Status;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;
import lombok.AllArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "message_status")
@Builder
public class MessageStatus {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;
    @JsonIgnore
    @OneToOne
    @JoinColumn(name = "message_id", unique = false)
    private Message message;
    private Long userId;
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private Status status; // DELIVERED / READ
    private LocalDateTime timestamp;
}