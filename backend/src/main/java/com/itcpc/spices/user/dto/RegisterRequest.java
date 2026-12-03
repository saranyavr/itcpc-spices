package com.itcpc.spices.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank String name,
        @NotBlank String username,
        @NotBlank @Size(min = 8, message = "must be at least 8 characters") String password,
        String phone) {
}
