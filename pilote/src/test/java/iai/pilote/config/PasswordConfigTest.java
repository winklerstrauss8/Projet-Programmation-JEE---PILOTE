package iai.pilote.config;

import iai.pilote.config.PasswordConfig;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class PasswordConfigTest {

    @Test
    void doitEncoderEtVerifierUnMotDePasse() {
        PasswordEncoder encoder = new PasswordConfig().passwordEncoder();

        String motDePasse = "MotDePasseTemporaire123!";
        String hash = encoder.encode(motDePasse);

        assertNotEquals(motDePasse, hash);
        assertTrue(encoder.matches(motDePasse, hash));
        assertFalse(encoder.matches("MauvaisMotDePasse", hash));
    }
}