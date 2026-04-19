package com.example.auth_service.controller;

import com.example.auth_service.dto.LoginRequest;
import com.example.auth_service.dto.LoginResponse;
import com.example.auth_service.security.JwtUtil;
import com.example.auth_service.service.UserService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService = new UserService();

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {

        if (!userService.isValidUser(
                request.getUsername(),
                request.getPassword())) {

            throw new RuntimeException("Invalid credentials");
        }

        String token = JwtUtil.generateToken(
                request.getUsername(),
                request.getUsername() + "@example.com",
                "USER"
        );

        return new LoginResponse(token);
    }
}
