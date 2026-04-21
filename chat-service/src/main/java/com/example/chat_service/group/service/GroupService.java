package com.example.chat_service.group.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.example.chat_service.client.UserInterface;
import com.example.chat_service.conversation.dto.ConversationDTO;
import com.example.chat_service.conversation.dto.LogEvent;
import com.example.chat_service.conversation.dto.MessageDTO;
import com.example.chat_service.conversation.models.Conversation;
import com.example.chat_service.conversation.models.ConversationParticipant;
import com.example.chat_service.conversation.models.ConversationParticipantId;
import com.example.chat_service.conversation.repository.ConversationParticipantRepository;
import com.example.chat_service.conversation.repository.ConversationRepository;
import com.example.chat_service.conversation.service.ConversationService;
import com.example.chat_service.conversation.service.MessageService;
import com.example.chat_service.group.dto.CreateGroupDTO;
import com.example.chat_service.group.dto.GroupDTO;
import com.example.chat_service.group.dto.UpdateGroupDTO;
import com.example.chat_service.group.models.GroupAdmin;
import com.example.chat_service.group.models.GroupAdminId;
import com.example.chat_service.group.models.Group;
import com.example.chat_service.group.repository.GroupAdminRepository;
import com.example.chat_service.group.repository.GroupRepository;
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
    private final MessageService messageService;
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
        Conversation conversation = new Conversation("group");
        List<ConversationParticipant> participants = List.of(
                new ConversationParticipant(new ConversationParticipantId(conversation.getId(), loggedInUserId)));
        conversation.addParticipants(participants);

        conversationRepository.save(conversation);
        kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Conversation created"));

        Group group = new Group(req, loggedInUserId, conversation);
        group.addAdmin(new GroupAdmin(new GroupAdminId(group.getId(), loggedInUserId), group));
        group = groupRepository.save(group);
        kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Group saved"));
        return group;
    }

    /************************************************************************************* */
    public String removeGroup(Long groupId) {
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
    public String joinGroup(Long groupId) {
        Long loggedInUserId = tokenUtil.getUserId().orElseThrow(() -> {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "User not found"));
            return new RuntimeException("User not found");
        });
        Conversation conversation = conversationRepository.findById(groupId).orElseThrow(() -> {
            kafkaTemplate.send("logs", new LogEvent().error("chat-service", "Conversation not found"));
            return new RuntimeException("Conversation not found");
        });
        ConversationParticipant conversationParticipant = new ConversationParticipant(
                new ConversationParticipantId(conversation.getId(), loggedInUserId), conversation);
        conversationParticipantRepository.save(conversationParticipant);
        kafkaTemplate.send("logs", new LogEvent().info("chat-service", "User joined the group successfully"));
        return "User joined the group successfully";
    }

    /************************************************************************************* */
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

        GroupAdmin GroupAdmin = new GroupAdmin(new GroupAdminId(groupId, userId));
        kafkaTemplate.send("logs", new LogEvent().info("chat-service", "Admin added successfully"));
        return groupAdminRepository.save(GroupAdmin);
    }

    /************************************************************************************* */
    public String removeAdmin(Long groupId, Long userId) {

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
