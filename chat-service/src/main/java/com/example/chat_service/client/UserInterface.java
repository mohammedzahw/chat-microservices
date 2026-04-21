package com.example.chat_service.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.chat_service.common.UserDTO;

@FeignClient(name = "user-service")
public interface UserInterface {

    @GetMapping("/api/v1/users/batch")
    public List<UserDTO> getUsersByIds(@RequestHeader("Authorization") String token, @RequestParam List<Long> ids);
}
