package com.gustavo.notesapi.security;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.time.Duration;

class JwtServiceTest {

    @Test
    void token_shouldBeValid_andContainUsername() {
        JwtProperties props = new JwtProperties();
        props.setSecret("01234567890123456789012345678901"); // 32+ chars for test
        props.setTtlSeconds(3600);

        JwtService jwt = new JwtService(props);

        String token = jwt.generateToken("gustavo");

        assertTrue(jwt.isValid(token));
        assertEquals("gustavo", jwt.extractUsername(token));
    }
}
