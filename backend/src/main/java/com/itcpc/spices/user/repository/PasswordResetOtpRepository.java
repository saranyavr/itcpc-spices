package com.itcpc.spices.user.repository;

import com.itcpc.spices.user.entity.PasswordResetOtp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PasswordResetOtpRepository extends JpaRepository<PasswordResetOtp, Long> {

    Optional<PasswordResetOtp> findFirstByUserIdAndUsedFalseOrderByIdDesc(Long userId);

    @Modifying
    @Query("update PasswordResetOtp o set o.used = true where o.userId = :userId and o.used = false")
    int invalidateAll(@Param("userId") Long userId);
}
