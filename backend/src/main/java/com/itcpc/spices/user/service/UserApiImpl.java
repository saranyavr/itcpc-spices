package com.itcpc.spices.user.service;

import com.itcpc.spices.user.UserApi;
import com.itcpc.spices.user.entity.Role;
import com.itcpc.spices.user.entity.TraderType;
import com.itcpc.spices.user.entity.User;
import com.itcpc.spices.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserApiImpl implements UserApi {

    private final UserRepository userRepository;

    public UserApiImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Long> findUserIdByUsername(String username) {
        if (username == null) {
            return Optional.empty();
        }
        return userRepository.findByUsernameIgnoreCase(username).map(User::getUserId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isSeller(String username) {
        if (username == null) {
            return false;
        }
        return userRepository.findByUsernameIgnoreCase(username)
                .map(u -> u.getRole() == Role.OWNER
                        || (u.getRole() == Role.TRADER
                            && (u.getTraderType() == TraderType.SELLER || u.getTraderType() == TraderType.BOTH)))
                .orElse(false);
    }
}
