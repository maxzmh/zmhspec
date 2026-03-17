package com.zmhspec.controller;

import com.zmhspec.dto.*;
import com.zmhspec.entity.User;
import com.zmhspec.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final com.zmhspec.repository.UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletResponse response) {
        User user = authService.register(request);
        authService.setAuthCookies(response, user);
        return ResponseEntity.ok(ApiResponse.success("注册成功"));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Void>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse response) {
        String clientIp = httpRequest.getRemoteAddr();
        User user = authService.login(request, clientIp);
        authService.setAuthCookies(response, user);
        return ResponseEntity.ok(ApiResponse.success("登录成功"));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletResponse response) {
        authService.clearAuthCookies(response);
        return ResponseEntity.ok(ApiResponse.success("登出成功"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<Void>> refresh(
            HttpServletRequest request,
            HttpServletResponse response) {
        String refreshToken = extractCookieValue(request, "refresh_token");
        User user = authService.refreshToken(refreshToken);
        authService.setAuthCookies(response, user);
        return ResponseEntity.ok(ApiResponse.success("令牌刷新成功"));
    }

    @PutMapping("/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(user, request);
        return ResponseEntity.ok(ApiResponse.success("密码修改成功"));
    }

    @PostMapping("/password/set")
    public ResponseEntity<ApiResponse<Void>> setPassword(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody SetPasswordRequest request) {
        authService.setPassword(user, request);
        return ResponseEntity.ok(ApiResponse.success("密码设置成功"));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<Void>> updateProfile(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpdateProfileRequest request) {
        authService.updateProfile(user, request);
        return ResponseEntity.ok(ApiResponse.success("个人信息更新成功"));
    }

    @GetMapping("/me")
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<UserInfoResponse>> getCurrentUser(
            @AuthenticationPrincipal User user) {
        User managedUser = userRepository.findById(user.getId()).orElseThrow();
        UserInfoResponse info = new UserInfoResponse();
        info.setId(managedUser.getId());
        info.setUsername(managedUser.getUsername());
        info.setEmail(managedUser.getEmail());
        info.setNickname(managedUser.getNickname());
        info.setAvatarUrl(managedUser.getAvatarUrl());
        info.setHasPassword(managedUser.getPasswordHash() != null);
        info.setRole(managedUser.getRole());
        info.setCreatedAt(managedUser.getCreatedAt());
        info.setOauthAccounts(
            managedUser.getOauthAccounts().stream().map(oa -> {
                UserInfoResponse.OAuthAccountInfo oaInfo = new UserInfoResponse.OAuthAccountInfo();
                oaInfo.setProvider(oa.getProvider());
                oaInfo.setProviderUserId(oa.getProviderUserId());
                return oaInfo;
            }).toList()
        );
        return ResponseEntity.ok(ApiResponse.success("获取用户信息成功", info));
    }

    @DeleteMapping("/account")
    public ResponseEntity<ApiResponse<Void>> deactivateAccount(
            @AuthenticationPrincipal User user,
            HttpServletResponse response) {
        authService.deactivateAccount(user);
        authService.clearAuthCookies(response);
        return ResponseEntity.ok(ApiResponse.success("账号已注销"));
    }

    @PostMapping("/account/recover")
    public ResponseEntity<ApiResponse<Void>> recoverAccount(
            @Valid @RequestBody RecoverAccountRequest request,
            HttpServletResponse response) {
        User user = authService.recoverAccount(request);
        authService.setAuthCookies(response, user);
        return ResponseEntity.ok(ApiResponse.success("账号恢复成功"));
    }

    private String extractCookieValue(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
