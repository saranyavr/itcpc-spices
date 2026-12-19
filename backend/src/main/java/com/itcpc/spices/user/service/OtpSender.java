package com.itcpc.spices.user.service;

import com.itcpc.spices.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * Delivers the password-reset OTP.
 * <p>
 * app.otp.sender=log   (default) prints the OTP in the server console. For local testing only.
 * app.otp.sender=email sends it by SMTP to the user's registered email. When the user typed a
 *                      mobile number, the OTP still goes to their registered email, because no
 *                      SMS provider is connected yet. Add one here (MSG91, Twilio, ...) when ready.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OtpSender {

    private final ObjectProvider<JavaMailSender> mailSender;

    @Value("${app.otp.sender:log}")
    private String mode;

    @Value("${app.otp.email-from:}")
    private String from;

    @Value("${app.otp.expiry-minutes:10}")
    private int expiryMinutes;

    public void send(User user, boolean typedEmail, String otp) {
        if (!"email".equalsIgnoreCase(mode)) {
            String where = typedEmail ? user.getEmail() : user.getPhoneNumber();
            log.warn("[DEV] Password reset OTP for {} is {} (valid {} min)", where, otp, expiryMinutes);
            return;
        }

        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null) {
            log.error("app.otp.sender is 'email' but SMTP is not configured (spring.mail.*). OTP not sent.");
            return;
        }

        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            if (!from.isBlank()) {
                mail.setFrom(from);
            }
            mail.setTo(user.getEmail());
            mail.setSubject("ITCPC Spices password reset code");
            mail.setText("Your password reset code is " + otp + ".\n\nIt is valid for " + expiryMinutes
                    + " minutes. If you did not ask for this, ignore this email.");
            sender.send(mail);
        } catch (Exception ex) {
            log.error("Could not send OTP email to user {}: {}", user.getUserId(), ex.getMessage());
        }
    }
}
