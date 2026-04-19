package com.tdeb.taskmanager.auth;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "this-is-a-32-byte-minimum-secret-for-tests-123456";

    @Test
    void generatesAndParsesToken() {
        JwtService jwt = new JwtService(SECRET, 60_000L);
        UUID userId = UUID.randomUUID();
        String token = jwt.generateToken(userId, "alice@example.com");

        assertThat(jwt.isValid(token)).isTrue();
        assertThat(jwt.extractUserId(token)).isEqualTo(userId);
        assertThat(jwt.extractEmail(token)).isEqualTo("alice@example.com");
    }

    @Test
    void rejectsTamperedToken() {
        JwtService jwt = new JwtService(SECRET, 60_000L);
        String token = jwt.generateToken(UUID.randomUUID(), "a@b.c");
        String tampered = token.substring(0, token.length() - 2) + "xx";
        assertThat(jwt.isValid(tampered)).isFalse();
    }

    @Test
    void rejectsShortSecret() {
        assertThatThrownBy(() -> new JwtService("too-short", 60_000L))
                .isInstanceOf(IllegalStateException.class);
    }
}
