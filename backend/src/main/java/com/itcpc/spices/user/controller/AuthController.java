
package com.itcpc.spices.user.controller;

import com.itcpc.spices.common.dto.ApiResponse;
import com.itcpc.spices.user.dto.AuthResponse;
import com.itcpc.spices.user.dto.ForgotPasswordRequest;
import com.itcpc.spices.user.dto.LoginRequest;
import com.itcpc.spices.user.dto.RegisterRequest;
import com.itcpc.spices.user.dto.ResetPasswordRequest;
import com.itcpc.spices.user.dto.UserResponse;
import com.itcpc.spices.user.service.AuthService;
import com.itcpc.spices.user.service.PasswordResetService;
import com.itcpc.spices.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final PasswordResetService passwordResetService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody RegisterRequest request) {
        UserResponse user = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        passwordResetService.requestOtp(request.identifier());
        return ResponseEntity.ok(Map.of("message", "If the account exists, an OTP has been sent"));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        passwordResetService.resetPassword(request.identifier(), request.otp(), request.newPassword());
        return ResponseEntity.ok(Map.of("message", "Password updated. You can sign in now"));
    }

    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me(@AuthenticationPrincipal UserDetails user) {
        List<String> roles = user.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .toList();
        return ApiResponse.ok(Map.of("username", user.getUsername(), "roles", roles));
    }
}
