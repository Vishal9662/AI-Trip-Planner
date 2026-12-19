package com.example.itinerary.service;

import com.example.itinerary.dto.AuthDtos;
import com.example.itinerary.entity.UserAccount;
import com.example.itinerary.repository.UserAccountRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    private final UserAccountRepository userRepo;
    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(UserAccountRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Transactional
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest req) {
        if (req.username() == null || req.username().isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (req.email() == null || req.email().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (req.phone() == null || req.phone().isBlank()) {
            throw new IllegalArgumentException("Phone is required");
        }
        if (req.password() == null || req.password().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }

        userRepo.findByEmail(req.email()).ifPresent(u -> {
            throw new IllegalArgumentException("Email already in use");
        });
        userRepo.findByUsername(req.username()).ifPresent(u -> {
            throw new IllegalArgumentException("Username already in use");
        });
        userRepo.findByPhone(req.phone()).ifPresent(u -> {
            throw new IllegalArgumentException("Phone already in use");
        });

        UserAccount user = new UserAccount();
        user.setUsername(req.username().trim());
        user.setEmail(req.email().trim().toLowerCase());
        user.setPhone(req.phone().trim());
        user.setPasswordHash(encoder.encode(req.password()));

        UserAccount saved = userRepo.save(user);
        return buildAuthResponse(saved);
    }

    @Transactional(readOnly = true)
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest req) {
        if (req.usernameOrEmailOrPhone() == null || req.usernameOrEmailOrPhone().isBlank()) {
            throw new IllegalArgumentException("Username / email / phone is required");
        }
        if (req.password() == null || req.password().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        String id = req.usernameOrEmailOrPhone().trim();
        Optional<UserAccount> candidate =
                userRepo.findByEmail(id.toLowerCase())
                        .or(() -> userRepo.findByUsername(id))
                        .or(() -> userRepo.findByPhone(id));

        UserAccount user = candidate.orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        if (!encoder.matches(req.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        return buildAuthResponse(user);
    }

    private AuthDtos.AuthResponse buildAuthResponse(UserAccount user) {
        // For now this is just a dummy opaque token the frontend can store.
        String token = "demo-" + UUID.randomUUID();
        AuthDtos.UserView view = new AuthDtos.UserView(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPhone()
        );
        return new AuthDtos.AuthResponse(token, view);
    }
}

