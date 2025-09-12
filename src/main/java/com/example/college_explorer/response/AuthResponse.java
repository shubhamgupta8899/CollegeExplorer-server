package com.example.college_explorer.response;

import com.example.college_explorer.model.User;

public class AuthResponse {
    private String message;
    private String token;
    private String role;
    private User user;  

    public AuthResponse() {}

    // Constructor without user
    public AuthResponse(String message, String token, String role) {
        this.message = message;
        this.token = token;
        this.role = role;
    }

    // Constructor with user
    public AuthResponse(String message, String token, String role, User user) {
        this.message = message;
        this.token = token;
        this.role = role;
        this.user = user;
    }

    // Getters and setters
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
