package com.liveplayerauction.auth;

public record AuthResponse(
        String token,
        String email,
        String role
) {
}