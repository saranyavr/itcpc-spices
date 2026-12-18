
package com.itcpc.spices.user.service;

import com.itcpc.spices.common.security.JwtUtil;
import com.itcpc.spices.common.exception.ResourceNotFoundException;
import com.itcpc.spices.user.dto.AuthResponse;
import com.itcpc.spices.user.dto.LoginRequest;
import com.itcpc.spices.user.entity.User;
import com.itcpc.spices.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    public AuthResponse login(LoginRequest request) {
        String identifier = request.identifier().trim();

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                identifier,
                                request.password()
                        )
                );

        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();

        User user = userRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String token = jwtUtil.generateToken(userDetails.getUsername(), user.getRole().name());

        return new AuthResponse(
                token,
                "Bearer",
                user.getUserId(),
                user.getEmail(),
                user.getRole().name(),
                user.getTraderType() == null ? null : user.getTraderType().name()
        );
    }
}
