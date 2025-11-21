package org.ecom.productcatalog.controller;

import lombok.RequiredArgsConstructor;
import org.ecom.productcatalog.auth.dto.*;
import org.ecom.productcatalog.auth.entities.User;
import org.ecom.productcatalog.auth.repository.UserRepository;
import org.ecom.productcatalog.auth.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        User createdUser = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "message", "User registered successfully. Check your email for a verification code.",
                        "user", createdUser
                ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        // AuthService already performs authentication
        LoginResponse response = authService.login(request);

        // Fetch user safely (do NOT throw exceptions here)
        User user = userRepository.findByEmail(request.getEmail()).orElse(null);

        return ResponseEntity.ok(
                Map.of(
                        "token", response.getToken(),
                        "user", user
                )
        );
    }

    @GetMapping("/verify")
    public ResponseEntity<?> verify(@RequestParam String email, @RequestParam String code) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getVerificationCode().equals(code)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid verification code"));
        }

        user.setVerified(true);
        user.setVerificationCode(null);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "Email verified successfully"));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        String message = authService.sendResetPasswordCode(request.getEmail());
        return ResponseEntity.ok(Map.of("message", message));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
        String message = authService.resetPassword(
                request.getEmail(),
                request.getCode(),
                request.getNewPassword()
        );
        return ResponseEntity.ok(Map.of("message", message));
    }
}
