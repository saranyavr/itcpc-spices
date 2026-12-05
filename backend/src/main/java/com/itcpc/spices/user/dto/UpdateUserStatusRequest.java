package com.itcpc.spices.user.dto;

import com.itcpc.spices.user.entity.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(

        @NotNull(message = "User status is required")
        UserStatus status

) {
}