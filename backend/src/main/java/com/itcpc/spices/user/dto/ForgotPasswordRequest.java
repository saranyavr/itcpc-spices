package com.itcpc.spices.user.dto;

import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequest(

        @NotBlank(message = "Enter your registered mobile number or email")
        String identifier

) {
}
