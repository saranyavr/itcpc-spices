package com.itcpc.spices.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** What a user may change on their own profile. Username, role, type and status stay fixed. */
public record UpdateProfileRequest(

        @NotBlank(message = "Full name is required")
        @Size(max = 150, message = "Full name is too long")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email")
        @Size(max = 255, message = "Email is too long")
        String email,

        @NotBlank(message = "Phone number is required")
        @Size(max = 20, message = "Phone number is too long")
        String phoneNumber

) {
}
