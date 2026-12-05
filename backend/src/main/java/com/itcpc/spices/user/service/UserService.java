
package com.itcpc.spices.user.service;

import com.itcpc.spices.user.dto.RegisterRequest;
import com.itcpc.spices.user.dto.UpdateUserStatusRequest;
import com.itcpc.spices.user.dto.UserResponse;

public interface UserService {

    UserResponse register(RegisterRequest request);

    UserResponse getUserById(Long userId);

    UserResponse updateUserStatus(
            Long userId,
            UpdateUserStatusRequest request
    );
}