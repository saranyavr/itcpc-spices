package com.itcpc.spices.user.service;

import com.itcpc.spices.common.exception.ResourceNotFoundException;
import com.itcpc.spices.user.dto.ChangePasswordRequest;
import com.itcpc.spices.user.dto.RegisterRequest;
import com.itcpc.spices.user.dto.UpdateProfileRequest;
import com.itcpc.spices.user.dto.UpdateUserStatusRequest;
import com.itcpc.spices.user.dto.UserResponse;
import com.itcpc.spices.user.entity.Role;
import com.itcpc.spices.user.entity.User;
import com.itcpc.spices.user.entity.UserStatus;
import com.itcpc.spices.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponse register(RegisterRequest request) {

        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String username = request.username().trim().toLowerCase(Locale.ROOT);
        String phoneNumber = request.phoneNumber().trim();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email already exists");
        }

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new IllegalArgumentException("Username already exists");
        }

        if (userRepository.existsByPhoneNumber(phoneNumber)) {
            throw new IllegalArgumentException("Phone number already exists");
        }

        User user = User.builder()
                .fullName(request.fullName().trim())
                .email(email)
                .username(username)
                .phoneNumber(phoneNumber)
                .password(passwordEncoder.encode(request.password()))
                .role(Role.TRADER)
                .traderType(request.traderType())
                .status(UserStatus.PENDING)
                .build();

        User savedUser = userRepository.save(user);

        return mapToResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return mapToResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getByUsername(String username) {
        return mapToResponse(findByUsername(username));
    }

    @Override
    public UserResponse updateProfile(String username, UpdateProfileRequest request) {

        User user = findByUsername(username);

        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String phoneNumber = request.phoneNumber().trim();

        if (!email.equalsIgnoreCase(user.getEmail()) && userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email already exists");
        }

        if (!phoneNumber.equals(user.getPhoneNumber()) && userRepository.existsByPhoneNumber(phoneNumber)) {
            throw new IllegalArgumentException("Phone number already exists");
        }

        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPhoneNumber(phoneNumber);

        return mapToResponse(userRepository.save(user));
    }

    @Override
    public void changePassword(String username, ChangePasswordRequest request) {

        User user = findByUsername(username);

        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        if (passwordEncoder.matches(request.newPassword(), user.getPassword())) {
            throw new IllegalArgumentException("New password must be different from the current password");
        }

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    private User findByUsername(String username) {
        return userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getUsers(UserStatus status) {

        List<User> users = (status == null)
                ? userRepository.findAllByOrderByUserIdDesc()
                : userRepository.findByStatusOrderByUserIdDesc(status);

        return users.stream().map(this::mapToResponse).toList();
    }

    @Override
    public UserResponse updateUserStatus(
            Long userId,
            UpdateUserStatusRequest request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (user.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Admin accounts cannot be blocked or deactivated");
        }

        user.setStatus(request.status());

        User updatedUser = userRepository.save(user);

        return mapToResponse(updatedUser);
    }

    private UserResponse mapToResponse(User user) {

        return new UserResponse(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getUsername(),
                user.getPhoneNumber(),
                user.getRole(),
                user.getTraderType(),
                user.getStatus()
        );
    }
}