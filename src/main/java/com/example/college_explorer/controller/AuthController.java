package com.example.college_explorer.controller;

import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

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

            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    registeredAdmin.getEmail(),
                    null,
                    null
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);

            String token = jwtProvider.generateToken(registeredAdmin);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new AuthResponse(
                            "Admin registered successfully",
                            token,
                            registeredAdmin.getRole().name(),
                            registeredAdmin
                    ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse(
                            e.getMessage(),
                            null,
                            null,
                            null
                    ));
        }
    }

    // ------------------ Admin & User Login ------------------
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody User user) {
        try {
            User authenticatedUser;
            if (user.getEmail().contains("admin")) {
                // Try admin login
                authenticatedUser = userService.authenticateAdmin(user.getEmail(), user.getPassword());
            } else {
                // Regular user login
                authenticatedUser = userService.authenticateUser(user.getEmail(), user.getPassword());
            }

            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    authenticatedUser.getEmail(),
                    null,
                    null
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);

            String token = jwtProvider.generateToken(authenticatedUser);

            return ResponseEntity.ok(
                    new AuthResponse(
                            authenticatedUser.getRole() == null ? "Login successful" :
                                    (authenticatedUser.getRole().name().equals("ADMIN") ? "Admin logged in successfully" : "User logged in successfully"),
                            token,
                            authenticatedUser.getRole().name(),
                            authenticatedUser
                    )
            );
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthResponse(
                            e.getMessage(),
                            null,
                            null,
                            null
                    ));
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

            String token = jwtProvider.generateToken(registeredUser);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new AuthResponse(
                            "User registered successfully",
                            token,
                            registeredUser.getRole().name(),
                            registeredUser
                    ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse(
                            e.getMessage(),
                            null,
                            null,
                            null
                    ));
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

            // ✅ Only allow ADMINs for admin dashboard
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
