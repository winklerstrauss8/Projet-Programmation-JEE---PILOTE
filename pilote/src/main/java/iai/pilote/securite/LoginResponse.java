package iai.pilote.securite;

public record LoginResponse(
        String token,
        String type,
        long expiresIn,
        String username,
        String role,
        boolean doitChangerMotDePasse) {
}