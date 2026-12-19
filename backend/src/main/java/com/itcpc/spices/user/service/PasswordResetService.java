package com.itcpc.spices.user.service;

import com.itcpc.spices.user.entity.PasswordResetOtp;
import com.itcpc.spices.user.entity.User;
import com.itcpc.spices.user.entity.UserStatus;
import com.itcpc.spices.user.repository.PasswordResetOtpRepository;
import com.itcpc.spices.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

/** Forgot password: send an OTP to the registered email or mobile, then reset with OTP + new password. */
@Service
@RequiredArgsConstructor
@Transactional
public class PasswordResetService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String INVALID = "Invalid or expired OTP";

    private final UserRepository userRepository;
    private final PasswordResetOtpRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpSender otpSender;

    @Value("${app.otp.expiry-minutes:10}")
    private int expiryMinutes;

    @Value("${app.otp.max-attempts:5}")
    private int maxAttempts;

    @Value("${app.otp.resend-seconds:60}")
    private int resendSeconds;

    /** Never tells the caller whether the account exists. */
    public void requestOtp(String identifier) {
        boolean typedEmail = identifier.contains("@");
        Optional<User> found = lookup(identifier);

        if (found.isEmpty() || found.get().getStatus() == UserStatus.BLOCKED) {
            return;
        }
        User user = found.get();

        Optional<PasswordResetOtp> last = otpRepository.findFirstByUserIdAndUsedFalseOrderByIdDesc(user.getUserId());
        if (last.isPresent() && last.get().getCreatedAt().isAfter(LocalDateTime.now().minusSeconds(resendSeconds))) {
            return;
        }

        otpRepository.invalidateAll(user.getUserId());

        String otp = String.format("%06d", RANDOM.nextInt(1_000_000));

        PasswordResetOtp row = new PasswordResetOtp();
        row.setUserId(user.getUserId());
        row.setOtpHash(passwordEncoder.encode(otp));
        row.setChannel(typedEmail ? "EMAIL" : "MOBILE");
        row.setExpiresAt(LocalDateTime.now().plusMinutes(expiryMinutes));
        otpRepository.save(row);

        otpSender.send(user, typedEmail, otp);
    }

    // A wrong OTP must still count as an attempt, so do not roll back on the failure we throw.
    @Transactional(noRollbackFor = IllegalArgumentException.class)
    public void resetPassword(String identifier, String otp, String newPassword) {
        User user = lookup(identifier).orElseThrow(() -> new IllegalArgumentException(INVALID));

        PasswordResetOtp row = otpRepository.findFirstByUserIdAndUsedFalseOrderByIdDesc(user.getUserId())
                .orElseThrow(() -> new IllegalArgumentException(INVALID));

        if (row.getExpiresAt().isBefore(LocalDateTime.now()) || row.getAttempts() >= maxAttempts) {
            row.setUsed(true);
            otpRepository.save(row);
            throw new IllegalArgumentException(INVALID);
        }

        if (!passwordEncoder.matches(otp, row.getOtpHash())) {
            row.setAttempts(row.getAttempts() + 1);
            otpRepository.save(row);
            throw new IllegalArgumentException(INVALID);
        }

        row.setUsed(true);
        otpRepository.save(row);

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    private Optional<User> lookup(String identifier) {
        String id = identifier.trim();
        return id.contains("@")
                ? userRepository.findByEmailIgnoreCase(id)
                : userRepository.findByPhoneNumber(id);
    }
}
