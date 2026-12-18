
package com.itcpc.spices.user.dto;

public record AuthResponse(

        String accessToken,
        String tokenType,
        Long userId,
        String email,
        String role,
        String traderType

) {}
