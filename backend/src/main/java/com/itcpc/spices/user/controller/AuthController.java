package com.itcpc.spices.user.controller;

import com.itcpc.spices.common.dto.ApiResponse;
import com.itcpc.spices.user.dto.AuthResponse;
import com.itcpc.spices.user.dto.LoginRequest;
import com.itcpc.spices.user.dto.RegisterRequest;
import com.itcpc.spices.user.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok("Registered", authService.register(request));
    }

    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me(@AuthenticationPrincipal UserDetails user) {
        List<String> roles = user.getAuthorities().stream().map(a -> a.getAuthority()).toList();
        return ApiResponse.ok(Map.of("username", user.getUsername(), "roles", roles));
    }
}
