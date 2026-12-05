package com.itcpc.spices.user.service;

import com.itcpc.spices.common.security.JwtUtil;
import com.itcpc.spices.user.dto.AuthResponse;
import com.itcpc.spices.user.dto.LoginRequest;
import com.itcpc.spices.user.entity.Role;
import com.itcpc.spices.user.entity.User;
import com.itcpc.spices.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void loginWithEmailSuccessfully() {
        String email = "trader@gmail.com";
        String password = "password123";

        User user = User.builder()
                .userId(1L)
                .email(email)
                .username("trader1")
                .password("encodedPassword")
                .role(Role.TRADER)
                .build();

        UserDetails userDetails =
                org.springframework.security.core.userdetails.User
                        .withUsername("trader1")
                        .password("encodedPassword")
                        .authorities("ROLE_TRADER")
                        .build();

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());

        when(authenticationManager.authenticate(any()))
                .thenReturn(authentication);
        when(userRepository.findByUsernameIgnoreCase("trader1"))
                .thenReturn(Optional.of(user));
        when(jwtUtil.generateToken("trader1", "TRADER"))
                .thenReturn("test-jwt-token");

        LoginRequest request = new LoginRequest(email, password);

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("test-jwt-token", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(1L, response.userId());
        assertEquals(email, response.email());
        assertEquals("TRADER", response.role());

        verify(authenticationManager, times(1)).authenticate(any());
        verify(jwtUtil, times(1)).generateToken("trader1", "TRADER");
    }
}
