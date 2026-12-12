package com.itcpc.spices.user;

import com.itcpc.spices.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserIdentityLookup {

    private final UserRepository userRepository;

    UserIdentityLookup(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<Long> findUserIdByUsername(String username) {
        return userRepository.findByUsernameIgnoreCase(username)
                .map(user -> user.getUserId());
    }
}
