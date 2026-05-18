package com.example.chat_service.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.example.chat_service.client.UserInterface;
import com.example.chat_service.dto.ConversationDTO;
import com.example.chat_service.dto.CreateGroupDTO;
import com.example.chat_service.dto.GroupDTO;
import com.example.chat_service.dto.LogEvent;
import com.example.chat_service.dto.UpdateGroupDTO;
import com.example.chat_service.model.Conversation;
import com.example.chat_service.model.ConversationParticipant;
import com.example.chat_service.model.Group;
import com.example.chat_service.model.GroupAdmin;
import com.example.chat_service.model.Embeddable.ConversationParticipantId;
import com.example.chat_service.model.Embeddable.GroupAdminId;
import com.example.chat_service.repository.ConversationParticipantRepository;
import com.example.chat_service.repository.ConversationRepository;
import com.example.chat_service.repository.GroupAdminRepository;
import com.example.chat_service.repository.GroupRepository;
import com.example.chat_service.common.UserDTO;
import com.example.chat_service.security.TokenUtil;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GroupService {
    private final GroupRepository groupRepository;
    private final ConversationRepository conversationRepository;
    private final ConversationParticipantRepository conversationParticipantRepository;
    private final GroupAdminRepository groupAdminRepository;
    private final TokenUtil tokenUtil;
    private final UserInterface userInterface;
    private final ConversationService conversationService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    /************************************************************************************* */
    @Transactional
    public Group createGroup(CreateGroupDTO req) {
        Long loggedInUserId = tokenUtil.getUserId().orElseThrow(() -> {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "User not found"));
            return new RuntimeException("User not found");
        });

        if (req.getName() == null) {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "Group name is required"));
            throw new RuntimeException("Group name is required");
        }
        Conversation conversation = Conversation.builder()
                .type("group")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        ConversationParticipant conversationParticipant = ConversationParticipant.builder()
                .id(new ConversationParticipantId(conversation.getId(), loggedInUserId))
                .build();
        conversation.addParticipants(List.of(conversationParticipant));

        conversationRepository.save(conversation);
        kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Conversation created"));

        Group group = Group.builder()
                .name(req.getName())
                .description(req.getDescription())
                .image(req.getImage())
                .ownerId(loggedInUserId)
                .conversation(conversation)
                .build();
        GroupAdmin groupAdmin = GroupAdmin.builder()
                .id(new GroupAdminId(group.getId(), loggedInUserId))
                .group(group)
                .build();
        group.addAdmin(groupAdmin);
        group = groupRepository.save(group);
        kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Group saved"));
        return group;
    }

    /************************************************************************************* */
    @SuppressWarnings("null")
    public String removeGroup(Long groupId) {
        @SuppressWarnings("null")
        Group group = groupRepository.findById(groupId).orElseThrow(() -> {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "Group not found"));
            return new RuntimeException("Group not found");
        });

        Long loggedInUserId = tokenUtil.getUserId().orElseThrow(() -> {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "User not found"));
            return new RuntimeException("User not found");
        });
        if (group.getOwnerId() != loggedInUserId) {
            kafkaTemplate.send("logs",
                    new LogEvent().error("chat-service", "You are not authorized to remove this group"));
            throw new RuntimeException("You are not authorized to remove this group");
        }

        groupRepository.deleteById(groupId);
        kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Group removed successfully"));
        return "Group removed successfully";
    }

    /************************************************************************************* */
    public GroupDTO getGroup(Long groupId) {
        @SuppressWarnings("null")
        Group group = groupRepository.findById(groupId).orElseThrow(() -> {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "Group not found"));
            return new RuntimeException("Group not found");
        });
        Conversation conversation = group.getConversation();
        List<UserDTO> admins = getAdmins(group.getGroupAdmin());
        List<UserDTO> participants = conversationService.getMembers(conversation.getParticipants());
        ConversationDTO conversationDTO = new ConversationDTO(conversation);
        kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Group fetched successfully"));
        return new GroupDTO(group, conversationDTO, admins, participants);
    }

    /************************************************************************************* */
    @SuppressWarnings("null")
    public String joinGroup(Long groupId) {
        Long loggedInUserId = tokenUtil.getUserId().orElseThrow(() -> {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "User not found"));
            return new RuntimeException("User not found");
        });
        @SuppressWarnings("null")
        Conversation conversation = conversationRepository.findById(groupId).orElseThrow(() -> {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "Conversation not found"));
            return new RuntimeException("Conversation not found");
        });
        ConversationParticipant conversationParticipant = ConversationParticipant.builder()
                .id(new ConversationParticipantId(conversation.getId(), loggedInUserId))
                .conversation(conversation)
                .build();
        conversationParticipantRepository.save(conversationParticipant);
        kafkaTemplate.send("logs", new LogEvent().info("chat-service", "User joined the group successfully"));
        return "User joined the group successfully";
    }

    /************************************************************************************* */
    @SuppressWarnings("null")
    public String leaveGroup(Long groupId) {
        // check if logged in user is the user want to leave
        Long loggedInUserId = tokenUtil.getUserId().orElseThrow(() -> {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "User not found"));
            return new RuntimeException("User not found");
        });

        // check if the user is the owner of the group
        if (groupRepository.findById(groupId).get().getOwnerId() == loggedInUserId) {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "You are the owner of the group"));
            throw new RuntimeException("You are the owner of the group");
        }

        groupAdminRepository.deleteById(new GroupAdminId(groupId, loggedInUserId));
        conversationParticipantRepository.deleteById(new ConversationParticipantId(groupId, loggedInUserId));

        return "User left the group successfully";
    }

    /************************************************************************************* */
    public String removeMember(Long groupId, Long userId) {
        Long loggedInUserId = tokenUtil.getUserId().orElseThrow(() -> {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "User not found"));
            return new RuntimeException("User not found");
        });
        if (!groupAdminRepository.existsById(new GroupAdminId(groupId, loggedInUserId))) {
            kafkaTemplate.send("logs",
                    new LogEvent().error("chat-service", "You are not authorized to remove member"));
            throw new RuntimeException("You are not authorized to remove member");
        }

        conversationParticipantRepository.deleteById(new ConversationParticipantId(groupId, userId));
        kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Member removed successfully"));
        return "Member removed successfully";
    }

    /************************************************************************************* */
    @SuppressWarnings("null")
    public GroupAdmin addAdmin(Long groupId, Long userId) {
        // check if group exists
        if (!groupRepository.existsById(groupId)) {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "Group not found"));
            throw new RuntimeException("Group not found");
        }
        // check if user is admin
        Long loggedInUserId = tokenUtil.getUserId().orElseThrow(() -> {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "User not found"));
            return new RuntimeException("User not found");
        });
        if (!groupAdminRepository.existsById(new GroupAdminId(groupId, loggedInUserId))) {
            kafkaTemplate.send("logs",
                    new LogEvent().error("chat-service", "You are not authorized to add admin"));
            throw new RuntimeException("You are not authorized to add admin");
        }

        GroupAdmin groupAdmin = GroupAdmin.builder()
                .id(new GroupAdminId(groupId, userId))
                .build();
        kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Admin added successfully"));
        return groupAdminRepository.save(groupAdmin);
    }

    /************************************************************************************* */
    public String removeAdmin(Long groupId, Long userId) {

        @SuppressWarnings("null")
        Group group = groupRepository.findById(groupId).orElseThrow(() -> {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "Group not found"));
            return new RuntimeException("Group not found");
        });
        // check if user is admin
        Long loggedInUserId = tokenUtil.getUserId().orElseThrow(() -> {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "User not found"));
            return new RuntimeException("User not found");
        });
        if (group.getOwnerId() != loggedInUserId) {
            kafkaTemplate.send("logs",
                    new LogEvent().error("chat-service", "You are not authorized to remove admin"));
            throw new RuntimeException("You are not authorized to remove admin");
        }

        groupAdminRepository.deleteById(new GroupAdminId(groupId, userId));
        kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Admin removed successfully"));
        return "Admin removed successfully";

    }

    /************************************************************************************* */
    public Group updateGroup(Long groupId, UpdateGroupDTO req) {
        // check if group exists
        if (groupId == null) {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "Group id is required"));
            throw new RuntimeException("Group id is required");
        }
        Group group = groupRepository.findById(groupId).orElseThrow(() -> {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "Group not found"));
            return new RuntimeException("Group not found");
        });

        Long loggedInUserId = tokenUtil.getUserId().orElseThrow(() -> {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "User not found"));
            return new RuntimeException("User not found");
        });
        if (group.getOwnerId() != loggedInUserId) {
            kafkaTemplate.send("logs",
                    new LogEvent().error("chat-service", "You are not authorized to update group"));
            throw new RuntimeException("You are not authorized to update group");
        }

        group.updateGroup(req);
        kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Group updated successfully"));
        return groupRepository.save(group);
    }

    /************************************************************************************* */
    public List<UserDTO> getAdmins(List<GroupAdmin> admins) {
        List<Long> ids = admins.stream().map(GroupAdmin::getAdminId)
                .collect(Collectors.toList());
        kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Admins fetched successfully"));
        return userInterface.getUsersByIds("Bearer " + tokenUtil.getTokenFromRequest(), ids);

    }
}
