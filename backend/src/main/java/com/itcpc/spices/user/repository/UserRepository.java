
package com.itcpc.spices.user.repository;

import com.itcpc.spices.user.entity.User;
import com.itcpc.spices.user.entity.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findByUsernameIgnoreCase(String username);

    Optional<User> findByPhoneNumber(String phoneNumber);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByPhoneNumber(String phoneNumber);

    List<User> findAllByOrderByUserIdDesc();

    List<User> findByStatusOrderByUserIdDesc(UserStatus status);

}
