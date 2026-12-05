package com.itcpc.spices.user.controller;

import com.itcpc.spices.common.exception.ResourceNotFoundException;
import com.itcpc.spices.user.dto.UpdateUserStatusRequest;
import com.itcpc.spices.user.dto.UserResponse;
import com.itcpc.spices.user.entity.Role;
import com.itcpc.spices.user.entity.TraderType;
import com.itcpc.spices.user.entity.UserStatus;
import com.itcpc.spices.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @Test
    void getUserByIdAllowsUserToAccessOwnRecord() {
        UserResponse user = createUserResponse();
        when(userService.getUserById(1L)).thenReturn(user);

        var response = userController.getUserById(1L, principal("traderone", "ROLE_TRADER"));

        assertEquals(200, response.getStatusCode().value());
        assertEquals(user, response.getBody());
    }

    @Test
    void getUserByIdHidesAnotherUsersRecord() {
        when(userService.getUserById(1L)).thenReturn(createUserResponse());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userController.getUserById(1L, principal("anotheruser", "ROLE_TRADER"))
        );
    }

    @Test
    void getUserByIdUsesSameNotFoundResponseForMissingUser() {
        when(userService.getUserById(2L))
                .thenThrow(new ResourceNotFoundException("User not found"));

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> userController.getUserById(2L, principal("anotheruser", "ROLE_TRADER"))
        );

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void getUserByIdAllowsAdminToAccessAnyRecord() {
        UserResponse user = createUserResponse();
        when(userService.getUserById(1L)).thenReturn(user);

        var response = userController.getUserById(1L, principal("admin", "ROLE_ADMIN"));

        assertEquals(user, response.getBody());
    }

    @Test
    void updateUserStatusReturnsUpdatedUser() {
        UpdateUserStatusRequest request = new UpdateUserStatusRequest(UserStatus.ACTIVE);
        UserResponse user = new UserResponse(
                1L, "Spice Trader", "trader@example.com", "traderone",
                "9000000001", Role.TRADER, TraderType.BUYER, UserStatus.ACTIVE
        );
        when(userService.updateUserStatus(1L, request)).thenReturn(user);

        var response = userController.updateUserStatus(1L, request);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(user, response.getBody());
        verify(userService).updateUserStatus(1L, request);
    }

    private UserDetails principal(String username, String authority) {
        return User.withUsername(username)
                .password("password")
                .authorities(authority)
                .build();
    }

    private UserResponse createUserResponse() {
        return new UserResponse(
                1L, "Spice Trader", "trader@example.com", "traderone",
                "9000000001", Role.TRADER, TraderType.BUYER, UserStatus.PENDING
        );
    }
}
