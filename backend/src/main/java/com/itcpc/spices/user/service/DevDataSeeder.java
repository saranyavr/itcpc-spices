package com.itcpc.spices.user.service;

import com.itcpc.spices.user.entity.Role;
import com.itcpc.spices.user.entity.User;
import com.itcpc.spices.user.entity.UserStatus;
import com.itcpc.spices.user.entity.TraderType;
import com.itcpc.spices.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile({"local", "dev"})
@RequiredArgsConstructor
public class DevDataSeeder {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedUsers() {
        return args -> {

            createUser("Admin", "admin@itcpc.com", "admin",
                    "9000000001", "Admin@123",
                    Role.ADMIN, null);

            createUser("Auctioneer", "auctioneer@itcpc.com", "auctioneer",
                    "9000000002", "Auction@123",
                    Role.AUCTIONEER, null);

            createUser("Buyer", "buyer@itcpc.com", "buyer",
                    "9000000003", "Buyer@123",
                    Role.TRADER, TraderType.BUYER);

            createUser("Seller", "seller@itcpc.com", "seller",
                    "9000000004", "Seller@123",
                    Role.TRADER, TraderType.SELLER);
        };
    }

    private void createUser(
            String fullName,
            String email,
            String username,
            String phoneNumber,
            String password,
            Role role,
            TraderType traderType) {

        if (userRepository.existsByEmailIgnoreCase(email)
                || userRepository.existsByUsernameIgnoreCase(username)
                || userRepository.existsByPhoneNumber(phoneNumber)) {
            return;
        }

        User user = User.builder()
                .fullName(fullName)
                .email(email)
                .username(username)
                .phoneNumber(phoneNumber)
                .password(passwordEncoder.encode(password))
                .role(role)
                .traderType(traderType)
                .status(UserStatus.ACTIVE)
                .build();

        userRepository.save(user);
    }
}