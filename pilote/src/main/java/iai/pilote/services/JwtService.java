package iai.pilote.services;

import iai.pilote.services.JwtService;

import iai.pilote.config.JwtProperties;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import javax.crypto.spec.SecretKeySpec;

import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;

import iai.pilote.models.Utilisateur;

@Service
public class JwtService {

    private final JwtProperties jwtProperties;
    private final JwtEncoder jwtEncoder;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;

        SecretKeySpec secretKey = new SecretKeySpec(
                jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8),
                "HmacSHA256");

        this.jwtEncoder = NimbusJwtEncoder
                .withSecretKey(secretKey)
                .build();
    }

    public String genererToken(Utilisateur utilisateur) {
        Instant maintenant = Instant.now();
        Instant expiration = maintenant.plus(
                jwtProperties.getExpirationSeconds(),
                ChronoUnit.SECONDS);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(utilisateur.getUsername())
                .claim("role", utilisateur.getRoleGlobal().name())
                .issuedAt(maintenant)
                .expiresAt(expiration)
                .build();

        return jwtEncoder
                .encode(JwtEncoderParameters.from(claims))
                .getTokenValue();
    }
}