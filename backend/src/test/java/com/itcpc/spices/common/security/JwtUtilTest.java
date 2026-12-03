package com.itcpc.spices.common.security;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    private static final String SECRET = Base64.getEncoder()
            .encodeToString("0123456789-0123456789-0123456789-ab".getBytes(StandardCharsets.UTF_8));

    @Test
    void validTokenIsAcceptedAndHasUsername() {
        JwtUtil jwt = new JwtUtil(SECRET, 60);
        String token = jwt.generateToken("admin", "ADMIN");

        assertThat(jwt.isValid(token)).isTrue();
        assertThat(jwt.extractUsername(token)).isEqualTo("admin");
    }

    @Test
    void tamperedTokenIsRejected() {
        JwtUtil jwt = new JwtUtil(SECRET, 60);
        String token = jwt.generateToken("admin", "ADMIN");

        assertThat(jwt.isValid(token + "x")).isFalse();
    }

    @Test
    void expiredTokenIsRejected() {
        JwtUtil jwt = new JwtUtil(SECRET, -1);
        String token = jwt.generateToken("admin", "ADMIN");

        assertThat(jwt.isValid(token)).isFalse();
    }
}
