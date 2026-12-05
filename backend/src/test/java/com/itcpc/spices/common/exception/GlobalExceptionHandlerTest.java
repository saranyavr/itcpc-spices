package com.itcpc.spices.common.exception;

import com.itcpc.spices.common.dto.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void disabledAccountReturnsForbidden() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.disabled(new DisabledException("disabled"));

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertFalse(response.getBody().success());
        assertEquals("Account is pending approval or inactive", response.getBody().message());
    }

    @Test
    void blockedAccountReturnsForbidden() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.locked(new LockedException("locked"));

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertFalse(response.getBody().success());
        assertEquals("Account is blocked", response.getBody().message());
    }
}
