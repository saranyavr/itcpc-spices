package com.itcpc.spices.user.service;

import com.itcpc.spices.user.entity.User;
import com.itcpc.spices.user.entity.UserStatus;
import com.itcpc.spices.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String identifier)
            throws UsernameNotFoundException {

        String value = identifier.trim();

        User user = userRepository.findByEmailIgnoreCase(value)
                .or(() -> userRepository.findByUsernameIgnoreCase(value))
                .or(() -> userRepository.findByPhoneNumber(value))
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        boolean active = user.getStatus() == UserStatus.ACTIVE;
        boolean notBlocked = user.getStatus() != UserStatus.BLOCKED;

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities("ROLE_" + user.getRole().name())
                .disabled(!active)
                .accountLocked(!notBlocked)
                .build();
    }
}