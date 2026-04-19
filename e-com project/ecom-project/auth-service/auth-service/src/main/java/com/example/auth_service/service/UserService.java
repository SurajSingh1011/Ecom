package com.example.auth_service.service;

import java.util.Map;

public class UserService {

    private static final Map<String, String> USERS = Map.of(
            "user", "password",
            "admin", "admin123"
    );

    public boolean isValidUser(String username, String password) {
        return USERS.containsKey(username)
                && USERS.get(username).equals(password);
    }
}
