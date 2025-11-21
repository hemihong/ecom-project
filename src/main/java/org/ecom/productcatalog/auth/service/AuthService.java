package org.ecom.productcatalog.auth.service;

import lombok.RequiredArgsConstructor;
import org.ecom.productcatalog.auth.dto.LoginRequest;
import org.ecom.productcatalog.auth.dto.LoginResponse;
import org.ecom.productcatalog.auth.dto.RegisterRequest;
import org.ecom.productcatalog.auth.entities.Role;
import org.ecom.productcatalog.auth.entities.User;
import org.ecom.productcatalog.auth.repository.RoleRepository;
import org.ecom.productcatalog.auth.repository.UserRepository;
import org.ecom.productcatalog.config.JwtUtils;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    // -----------------------------------------------------
    // REGISTER
    // -----------------------------------------------------
    public User register(RegisterRequest request) {

        Role customerRole = roleRepository.findByName("ROLE_CUSTOMER")
                .orElseThrow(() -> new RuntimeException("Default role not found"));

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setContact(request.getContact());
        user.setAddress(request.getAddress());

        user.setRoles(new HashSet<>());
        user.getRoles().add(customerRole);

        // verification code
        String code = String.valueOf((int)(Math.random() * 900000) + 100000);
        user.setVerified(false);
        user.setVerificationCode(code);

        return userRepository.save(user);
    }

    // -----------------------------------------------------
    // LOGIN (FIXED)
    // -----------------------------------------------------
    public LoginResponse login(LoginRequest request) {

        // 1) Authenticate credentials using Spring Security
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(), request.getPassword()
                )
        );

        // 2) Load user for verification
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (!user.isVerified()) {
            throw new RuntimeException("Please verify your email before logging in");
        }

        // 3) Generate JWT
        String token = jwtUtils.generateToken(user.getEmail());

        return new LoginResponse(token, user.getEmail());
    }

    // -----------------------------------------------------
    // SEND RESET PASSWORD CODE
    // -----------------------------------------------------
    public String sendResetPasswordCode(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email not found"));

        String code = String.valueOf((int)(Math.random() * 900000) + 100000);
        user.setResetCode(code);
        userRepository.save(user);

        // ❗ You can send email here if needed
        // emailService.sendVerificationEmail(email, code);

        return "Reset code sent to your email.";
    }

    // -----------------------------------------------------
    // RESET PASSWORD
    // -----------------------------------------------------
    public String resetPassword(String email, String code, String newPassword) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getResetCode() == null || !user.getResetCode().equals(code)) {
            throw new RuntimeException("Invalid reset code");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetCode(null);
        userRepository.save(user);

        return "Password reset successfully.";
    }
}
