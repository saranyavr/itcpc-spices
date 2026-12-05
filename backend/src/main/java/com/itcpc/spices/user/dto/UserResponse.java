
package com.itcpc.spices.user.dto;

import com.itcpc.spices.user.entity.Role;
import com.itcpc.spices.user.entity.TraderType;
import com.itcpc.spices.user.entity.UserStatus;

public record UserResponse(
        Long userId,
        String fullName,
        String email,
        String username,
        String phoneNumber,
        Role role,
        TraderType traderType,
        UserStatus status
) {
}