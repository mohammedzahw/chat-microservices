package com.example.user_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.user_service.dto.LoginRequestDTO;
import com.example.user_service.dto.RegisterRequestDTO;
import com.example.user_service.dto.Response;
import com.example.user_service.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService service;

    @PostMapping("/register")
    public Response register(@RequestBody RegisterRequestDTO req) {
        try {
            return Response.success(service.register(req));
        } catch (Exception e) {
            return Response.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @PostMapping("/login")
    public Response login(@RequestBody LoginRequestDTO req) {
        try {
            return Response.success(service.login(req));
        } catch (Exception e) {
            return Response.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

}
