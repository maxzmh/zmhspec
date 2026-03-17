package com.zmhspec.service;

import com.zmhspec.entity.PasswordResetToken;
import com.zmhspec.entity.User;
import com.zmhspec.repository.PasswordResetTokenRepository;
import com.zmhspec.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    private static final int MAX_REQUESTS_PER_HOUR = 3;

    @Transactional
    public void requestReset(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("该邮箱未注册"));

        // Rate limit check
        long recentRequests = tokenRepository.countByUserEmailAndUsedFalseAndExpiresAtAfter(
                email, LocalDateTime.now());
        if (recentRequests >= MAX_REQUESTS_PER_HOUR) {
            throw new IllegalStateException("密码重置请求过于频繁，请稍后再试");
        }

        // Generate token
        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUser(user);
        resetToken.setToken(token);
        resetToken.setExpiresAt(LocalDateTime.now().plusHours(1));
        tokenRepository.save(resetToken);

        // Send email
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("密码重置");
        message.setText("您的密码重置链接：\n\n"
                + "http://localhost:3000/reset-password?token=" + token
                + "\n\n此链接1小时内有效。");
        mailSender.send(message);
    }

    @Transactional
    public void confirmReset(String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepository.findByTokenAndUsedFalse(token)
                .orElseThrow(() -> new IllegalArgumentException("无效的重置令牌"));

        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("重置链接已过期，请重新申请");
        }

        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        resetToken.setUsed(true);
        tokenRepository.save(resetToken);
    }
}
