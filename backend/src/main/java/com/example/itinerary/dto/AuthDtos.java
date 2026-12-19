package com.example.itinerary.dto;

import java.util.UUID;

public class AuthDtos {

    public record RegisterRequest(
            String username,
            String email,
            String phone,
            String password
    ) {}

    public record LoginRequest(
            String usernameOrEmailOrPhone,
            String password
    ) {}

    public record UserView(
            UUID id,
            String username,
            String email,
            String phone
    ) {}

    public record AuthResponse(
            String token,
            UserView user
    ) {}
}

