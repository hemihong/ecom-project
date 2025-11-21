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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.ecom.productcatalog.auth.service.EmailService;



import java.util.HashSet;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final EmailService emailService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    public User register(RegisterRequest request) {

        Role defaultRole = roleRepository.findByName("ROLE_CUSTOMER")
                .orElseThrow(() -> new RuntimeException("Default Role Not Found"));

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setContact(request.getContact());
        user.setAddress(request.getAddress());
        user.setRoles(new HashSet<>());
        user.getRoles().add(defaultRole);

        // generate code
        String code = String.valueOf((int)(Math.random() * 900000) + 100000);
        user.setVerificationCode(code);
        user.setVerified(false);

        User saved = userRepository.save(user);

        // send email
        emailService.sendVerificationEmail(saved.getEmail(), code);

        return saved;
    }

    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.isVerified()) {
            throw new RuntimeException("Please verify your email before logging in!");
        }

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        String token = jwtUtils.generateToken(request.getEmail());

        return new LoginResponse(token, request.getEmail());
    }

}
