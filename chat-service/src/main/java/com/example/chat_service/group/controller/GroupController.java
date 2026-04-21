package com.example.chat_service.group.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.chat_service.common.Response;
import com.example.chat_service.group.dto.CreateGroupDTO;
import com.example.chat_service.group.dto.UpdateGroupDTO;
import com.example.chat_service.group.service.GroupService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/groups")
@RequiredArgsConstructor
public class GroupController {
    private final GroupService groupService;

    @PostMapping("")
    public Response createGroup(@RequestBody CreateGroupDTO req) {
        try {
            return Response.success(groupService.createGroup(req));
        } catch (Exception e) {
            return Response.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**************************************************************************** */
    @DeleteMapping("/{groupId}")
    public Response removeGroup(@PathVariable Long groupId) {
        try {
            return Response.success(groupService.removeGroup(groupId));
        } catch (Exception e) {
            return Response.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**************************************************************************** */

    @PostMapping("/{groupId}/members")
    public Response joinGroup(@PathVariable Long groupId) {
        try {
            return Response.success(groupService.joinGroup(groupId));
        } catch (Exception e) {
            return Response.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**************************************************************************** */

    @DeleteMapping("/{groupId}/members/me")
    public Response leaveGroup(@PathVariable Long groupId) {
        try {
            return Response.success(groupService.leaveGroup(groupId));
        } catch (Exception e) {
            return Response.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**************************************************************************** */
    @DeleteMapping("/{groupId}/members/{userId}")
    public Response removeMember(@PathVariable Long groupId, @PathVariable Long userId) {
        try {
            return Response.success(groupService.removeMember(groupId, userId));
        } catch (Exception e) {
            return Response.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**************************************************************************** */
    @PostMapping("/{groupId}/admins/{userId}")
    public Response addAdmin(@PathVariable Long groupId, @PathVariable Long userId) {
        try {
            return Response.success(groupService.addAdmin(groupId, userId));
        } catch (Exception e) {
            return Response.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**************************************************************************** */
    @DeleteMapping("/{groupId}/admins/{userId}")
    public Response removeAdmin(@PathVariable Long groupId, @PathVariable Long userId) {
        try {
            return Response.success(groupService.removeAdmin(groupId, userId));
        } catch (Exception e) {
            return Response.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**************************************************************************** */
    @PutMapping("/{groupId}")
    public Response updateGroup(@PathVariable Long groupId, @RequestBody UpdateGroupDTO req) {
        try {
            return Response.success(groupService.updateGroup(groupId, req));
        } catch (Exception e) {
            return Response.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**************************************************************************** */
    @GetMapping("/{groupId}")
    public Response getGroup(@PathVariable Long groupId) {
        try {
            return Response.success(groupService.getGroup(groupId));
        } catch (Exception e) {
            return Response.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

}
