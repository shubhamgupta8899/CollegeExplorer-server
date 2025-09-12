package com.example.college_explorer.dto;

import com.example.college_explorer.model.Role;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JwtAuthResponse {
    private String token;
    private Role role;
}