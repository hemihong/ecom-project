package org.ecom.productcatalog.controller;

import lombok.RequiredArgsConstructor;
import org.ecom.productcatalog.auth.dto.LoginRequest;
import org.ecom.productcatalog.auth.dto.LoginResponse;
import org.ecom.productcatalog.auth.dto.RegisterRequest;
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

        // USE SERVICE — this ensures VERIFIED CHECK WORKS
        LoginResponse response = authService.login(request);

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(Map.of(
                "token", response.getToken(),
                "user", user
        ));
    }

    @GetMapping("/me")
    public ResponseEntity<?> currentUser(@RequestParam String email) {
        return ResponseEntity.ok(Map.of("email", email));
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
}
