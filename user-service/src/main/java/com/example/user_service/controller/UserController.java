package com.example.user_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.user_service.dto.Response;
import com.example.user_service.dto.UserDTO;
import com.example.user_service.service.UserService;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Data
public class UserController {

    private final UserService service;

    /************************************************************** */
    @GetMapping("/{userId}")
    public Response getUser(@PathVariable Long userId) {
        try {
            return Response.success(service.getUser(userId));
        } catch (Exception e) {
            return Response.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /************************************************************** */
    @GetMapping("/batch")
    public List<UserDTO> getUsersByIds(@RequestParam List<Long> ids) {
        return service.getUsersByIds(ids);
    }

    /************************************************************** */
}
