package com.marcus.chronos.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordEncoderConfigTest {

    private final PasswordEncoder encoder = new PasswordEncoderConfig().passwordEncoder();

    @Test
    void hashesAndMatchesPassword() {
        String hash = encoder.encode("senha-secreta");

        assertNotEquals("senha-secreta", hash);
        assertTrue(encoder.matches("senha-secreta", hash));
        assertFalse(encoder.matches("senha-errada", hash));
    }
}
