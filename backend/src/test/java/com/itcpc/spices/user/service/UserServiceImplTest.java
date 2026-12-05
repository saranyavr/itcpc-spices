package com.itcpc.spices.user.service;

import com.itcpc.spices.common.exception.ResourceNotFoundException;
import com.itcpc.spices.user.dto.RegisterRequest;
import com.itcpc.spices.user.dto.UpdateUserStatusRequest;
import com.itcpc.spices.user.dto.UserResponse;
import com.itcpc.spices.user.entity.Role;
import com.itcpc.spices.user.entity.TraderType;
import com.itcpc.spices.user.entity.User;
import com.itcpc.spices.user.entity.UserStatus;
import com.itcpc.spices.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void registerNormalizesIdentityAndCreatesPendingTrader() {
        RegisterRequest request = new RegisterRequest(
                "  Spice Trader  ",
                "Trader@Example.com",
                " TraderOne ",
                " 9000000001 ",
                "password123",
                TraderType.BUYER
        );
        when(passwordEncoder.encode("password123")).thenReturn("encoded");
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.register(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertEquals("Spice Trader", savedUser.getFullName());
        assertEquals("trader@example.com", savedUser.getEmail());
        assertEquals("traderone", savedUser.getUsername());
        assertEquals("9000000001", savedUser.getPhoneNumber());
        assertEquals("encoded", savedUser.getPassword());
        assertEquals(Role.TRADER, savedUser.getRole());
        assertEquals(TraderType.BUYER, savedUser.getTraderType());
        assertEquals(UserStatus.PENDING, savedUser.getStatus());
        assertEquals("trader@example.com", response.email());
        assertEquals("traderone", response.username());
        verify(passwordEncoder).encode("password123");
    }

    @Test
    void registerRejectsExistingEmail() {
        RegisterRequest request = new RegisterRequest(
                "Spice Trader", "trader@example.com", "traderone",
                "9000000001", "password123", TraderType.BUYER
        );
        when(userRepository.existsByEmailIgnoreCase("trader@example.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> userService.register(request));
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void registerRejectsExistingUsername() {
        RegisterRequest request = new RegisterRequest(
                "Spice Trader", "trader@example.com", "traderone",
                "9000000001", "password123", TraderType.BUYER
        );
        when(userRepository.existsByUsernameIgnoreCase("traderone")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> userService.register(request));
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void registerRejectsExistingPhoneNumber() {
        RegisterRequest request = new RegisterRequest(
                "Spice Trader", "trader@example.com", "traderone",
                "9000000001", "password123", TraderType.BUYER
        );
        when(userRepository.existsByPhoneNumber("9000000001")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> userService.register(request));
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void getUserByIdReturnsMappedUser() {
        User user = createUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponse response = userService.getUserById(1L);

        assertEquals(1L, response.userId());
        assertEquals("Spice Trader", response.fullName());
        assertEquals("trader@example.com", response.email());
        assertEquals("traderone", response.username());
        assertEquals("9000000001", response.phoneNumber());
        assertEquals(Role.TRADER, response.role());
        assertEquals(TraderType.BUYER, response.traderType());
        assertEquals(UserStatus.PENDING, response.status());
    }

    @Test
    void getUserByIdThrowsWhenUserDoesNotExist() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(1L));
    }

    @Test
    void updateUserStatusSavesAndReturnsUpdatedUser() {
        User user = createUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        UserResponse response = userService.updateUserStatus(
                1L, new UpdateUserStatusRequest(UserStatus.ACTIVE));

        assertEquals(UserStatus.ACTIVE, user.getStatus());
        assertEquals(UserStatus.ACTIVE, response.status());
        verify(userRepository).save(user);
    }

    @Test
    void updateUserStatusThrowsWhenUserDoesNotExist() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.updateUserStatus(1L, new UpdateUserStatusRequest(UserStatus.ACTIVE))
        );
        verify(userRepository, never()).save(any(User.class));
    }

    private User createUser() {
        return User.builder()
                .userId(1L)
                .fullName("Spice Trader")
                .email("trader@example.com")
                .username("traderone")
                .phoneNumber("9000000001")
                .password("encoded")
                .role(Role.TRADER)
                .traderType(TraderType.BUYER)
                .status(UserStatus.PENDING)
                .build();
    }
}
