package com.example.college_explorer.controller;

import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.college_explorer.configuration.JwtProvider;
import com.example.college_explorer.model.User;
import com.example.college_explorer.response.AuthResponse;
import com.example.college_explorer.service.EmailService;
import com.example.college_explorer.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtProvider jwtProvider;

    @Autowired
    private EmailService emailService;

    // ------------------ Admin Registration ------------------
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> registerAdmin(@RequestBody User user) {
        try {
            User registeredAdmin = userService.registerAdmin(user);

            // Authenticate session
            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    registeredAdmin.getEmail(),
                    null,
                    null
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Generate tokens using email only
            String accessToken = jwtProvider.generateAccessToken(registeredAdmin.getEmail());
            String refreshToken = jwtProvider.generateRefreshToken(registeredAdmin.getEmail());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new AuthResponse(
                            "Admin registered successfully",
                            accessToken,
                            refreshToken,
                            registeredAdmin.getRole().name(),
                            registeredAdmin
                    ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse(e.getMessage(), null, null, null, null));
        }
    }

    // ------------------ Admin & User Login ------------------
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody User user) {
        try {
            User authenticatedUser;
            if (user.getEmail().contains("admin")) {
                authenticatedUser = userService.authenticateAdmin(user.getEmail(), user.getPassword());
            } else {
                authenticatedUser = userService.authenticateUser(user.getEmail(), user.getPassword());
            }

            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    authenticatedUser.getEmail(),
                    null,
                    null
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Generate tokens using email only
            String accessToken = jwtProvider.generateAccessToken(authenticatedUser.getEmail());
            String refreshToken = jwtProvider.generateRefreshToken(authenticatedUser.getEmail());

            return ResponseEntity.ok(new AuthResponse(
                    authenticatedUser.getRole() == null ? "Login successful" :
                            (authenticatedUser.getRole().name().equals("ADMIN") ? "Admin logged in successfully" : "User logged in successfully"),
                    accessToken,
                    refreshToken,
                    authenticatedUser.getRole().name(),
                    authenticatedUser
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthResponse(e.getMessage(), null, null, null, null));
        }
    }

    // ------------------ User Signup ------------------
    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> registerUser(@RequestBody User user) {
        try {
            User registeredUser = userService.registerUser(user);

            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    registeredUser.getEmail(),
                    null,
                    null
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);

            String accessToken = jwtProvider.generateAccessToken(registeredUser.getEmail());
            String refreshToken = jwtProvider.generateRefreshToken(registeredUser.getEmail());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new AuthResponse(
                            "User registered successfully",
                            accessToken,
                            refreshToken,
                            registeredUser.getRole().name(),
                            registeredUser
                    ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse(e.getMessage(), null, null, null, null));
        }
    }

    // ------------------ Verify Token ------------------
    @GetMapping("/verify")
    public ResponseEntity<?> verifyToken(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Missing or invalid Authorization header"));
            }

            String token = authHeader.substring(7);
            boolean isValid = jwtProvider.validateToken(token);

            if (!isValid) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }

            String email = jwtProvider.getEmailFromToken(token);
            User user = userService.findByEmail(email);

            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "User not found"));
            }

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "role", user.getRole().name(),
                    "email", user.getEmail()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Token verification failed"));
        }
    }

    // ------------------ Refresh Token ------------------
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");

        if (refreshToken == null || refreshToken.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Refresh token is required"));
        }

        boolean isValid = jwtProvider.validateToken(refreshToken);
        if (!isValid) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Invalid refresh token"));
        }

        String email = jwtProvider.getEmailFromToken(refreshToken);
        User user = userService.findByEmail(email);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "User not found"));
        }

        String newAccessToken = jwtProvider.generateAccessToken(user.getEmail());

        return ResponseEntity.ok(Map.of(
                "success", true,
                "accessToken", newAccessToken,
                "refreshToken", refreshToken
        ));
    }

    // ------------------ Forgot Password ------------------
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");

        if (email == null || email.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email is required"));
        }

        User user = userService.findByEmail(email);
        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email not found"));
        }

        String token = UUID.randomUUID().toString();
        userService.savePasswordResetToken(user.getId(), token);

        String resetLink = "http://localhost:5173/reset-password?token=" + token;

        emailService.sendEmail(email, "Password Reset Request",
                "Click the link to reset your password: " + resetLink);

        return ResponseEntity.ok(Map.of("message", "Password reset link sent to your email"));
    }

    // ------------------ Reset Password ------------------
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String token = request.get("token");
        String newPassword = request.get("password");

        if (token == null || newPassword == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Token and new password are required"));
        }

        User user = userService.findByResetToken(token);
        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid or expired token"));
        }

        userService.updatePassword(user.getId(), newPassword);
        userService.clearResetToken(user.getId());

        return ResponseEntity.ok(Map.of("message", "Password updated successfully"));
    }
}
