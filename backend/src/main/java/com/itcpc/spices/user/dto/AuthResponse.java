package com.itcpc.spices.user.dto;

public record AuthResponse(String token, String username, String role) {
}
