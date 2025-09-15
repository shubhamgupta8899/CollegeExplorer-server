package com.example.college_explorer.response;

import com.example.college_explorer.model.User;

public class AuthResponse {
    private String message;
    private String accessToken;
    private String refreshToken;
    private String role;
    private User user;

    public AuthResponse() {}

    // Constructor with tokens + user
    public AuthResponse(String message, String accessToken, String refreshToken, String role, User user) {
        this.message = message;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.role = role;
        this.user = user;
    }

    // Constructor without user (optional use)
    public AuthResponse(String message, String accessToken, String refreshToken, String role) {
        this.message = message;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.role = role;
    }

    // Getters
    public String getMessage() {
        return message;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public String getRole() {
        return role;
    }

    public User getUser() {
        return user;
    }

    // Setters
    public void setMessage(String message) {
        this.message = message;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
