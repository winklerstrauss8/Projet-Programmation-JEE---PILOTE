package iai.pilote.dto;

import iai.pilote.dto.LoginResponse;

public record LoginResponse(
        String token,
        String type,
        long expiresIn,
        String username,
        String role,
        boolean doitChangerMotDePasse) {
}