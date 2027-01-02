package iai.pilote.dto;

public record LoginResponse(
        String accessToken,
        String type,
        long expiresIn,
        String username,
        String role,
        boolean mustChangePassword) {
}


