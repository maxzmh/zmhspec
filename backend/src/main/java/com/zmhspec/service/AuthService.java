package com.zmhspec.service;

import com.zmhspec.dto.*;
import com.zmhspec.entity.User;
import com.zmhspec.repository.UserRepository;
import com.zmhspec.security.JwtTokenProvider;
import com.zmhspec.security.LoginRateLimiter;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final LoginRateLimiter loginRateLimiter;

    @Value("${app.cookie.secure:false}")
    private boolean cookieSecure;

    @Transactional
    public User register(RegisterRequest request) {
        if (userRepository.existsByUsernameAndStatus(request.getUsername(), "active")) {
            throw new IllegalArgumentException("用户名已被使用");
        }
        if (userRepository.existsByEmailAndStatus(request.getEmail(), "active")) {
            throw new IllegalArgumentException("邮箱已被注册");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        if (userRepository.count() == 0) {
            user.setRole("admin");
        }

        return userRepository.save(user);
    }

    public User login(LoginRequest request, String clientIp) {
        if (loginRateLimiter.isBlocked(clientIp)) {
            throw new IllegalStateException("登录尝试次数过多，请15分钟后再试");
        }

        User user = userRepository.findByUsernameOrEmail(
                request.getUsernameOrEmail(), request.getUsernameOrEmail())
                .orElse(null);

        if (user == null || user.getPasswordHash() == null
                || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            loginRateLimiter.recordFailedAttempt(clientIp);
            throw new IllegalArgumentException("用户名或密码错误");
        }

        if ("disabled".equals(user.getStatus())) {
            loginRateLimiter.recordSuccessfulAttempt(clientIp);
            throw new IllegalArgumentException("该账号已被禁用，请联系管理员");
        }

        if ("deleted".equals(user.getStatus())) {
            loginRateLimiter.recordSuccessfulAttempt(clientIp);
            throw new AccountDeletedException("该账号已注销，是否恢复？", user.getId());
        }

        loginRateLimiter.recordSuccessfulAttempt(clientIp);
        return user;
    }

    public void setAuthCookies(HttpServletResponse response, User user) {
        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getUsername());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId(), user.getUsername());

        response.addCookie(createCookie("access_token", accessToken, 15 * 60));
        response.addCookie(createCookie("refresh_token", refreshToken, 7 * 24 * 60 * 60));
    }

    public void clearAuthCookies(HttpServletResponse response) {
        response.addCookie(createCookie("access_token", "", 0));
        response.addCookie(createCookie("refresh_token", "", 0));
    }

    @Transactional
    public void updateProfile(User user, UpdateProfileRequest request) {
        user.setNickname(request.getNickname());
        user.setAvatarUrl(request.getAvatarUrl());
        userRepository.save(user);
    }

    @Transactional
    public void changePassword(User user, ChangePasswordRequest request) {
        if (user.getPasswordHash() == null
                || !passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("旧密码错误");
        }
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Transactional
    public void setPassword(User user, SetPasswordRequest request) {
        if (user.getPasswordHash() != null) {
            throw new IllegalArgumentException("已有密码，请使用修改密码功能");
        }
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);
    }

    @Transactional
    public void deactivateAccount(User user) {
        String prefix = "deleted_" + user.getId() + "_";
        user.setUsername(prefix + user.getUsername());
        user.setEmail(prefix + user.getEmail());
        user.setStatus("deleted");
        user.setDeletedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    @Transactional
    public User recoverAccount(RecoverAccountRequest request) {
        // Find deleted user by trying original email pattern
        String email = request.getEmail();
        String password = request.getPassword();

        // Search all users for a deleted one whose original email matches
        User user = userRepository.findAll().stream()
                .filter(u -> "deleted".equals(u.getStatus()))
                .filter(u -> {
                    String prefix = "deleted_" + u.getId() + "_";
                    String originalEmail = u.getEmail().startsWith(prefix)
                            ? u.getEmail().substring(prefix.length()) : u.getEmail();
                    return originalEmail.equals(email);
                })
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未找到可恢复的账号"));

        // Verify password
        if (user.getPasswordHash() == null
                || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("密码错误");
        }

        // Restore original email
        String prefix = "deleted_" + user.getId() + "_";
        String originalEmail = user.getEmail().substring(prefix.length());
        String originalUsername = user.getUsername().substring(prefix.length());

        // Check email conflict
        if (userRepository.existsByEmailAndStatus(originalEmail, "active")) {
            throw new IllegalArgumentException("原邮箱已被其他账号使用，无法恢复");
        }

        // Check username conflict
        if (request.getNewUsername() != null && !request.getNewUsername().isBlank()) {
            originalUsername = request.getNewUsername();
        }
        if (userRepository.existsByUsernameAndStatus(originalUsername, "active")) {
            throw new IllegalArgumentException("用户名 '" + originalUsername + "' 已被占用，请提供新用户名");
        }

        user.setEmail(originalEmail);
        user.setUsername(originalUsername);
        user.setStatus("active");
        user.setDeletedAt(null);
        return userRepository.save(user);
    }

    public User refreshToken(String refreshToken) {
        if (refreshToken == null || !jwtTokenProvider.validateToken(refreshToken)
                || !"refresh".equals(jwtTokenProvider.getTokenType(refreshToken))) {
            throw new IllegalArgumentException("无效的刷新令牌");
        }

        Long userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
    }

    private Cookie createCookie(String name, String value, int maxAge) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(true);
        cookie.setSecure(cookieSecure);
        cookie.setPath("/");
        cookie.setMaxAge(maxAge);
        return cookie;
    }
}
