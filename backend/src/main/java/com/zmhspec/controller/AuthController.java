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

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserInfoResponse>> getCurrentUser(
            @AuthenticationPrincipal User user) {
        UserInfoResponse info = new UserInfoResponse();
        info.setId(user.getId());
        info.setUsername(user.getUsername());
        info.setEmail(user.getEmail());
        info.setCreatedAt(user.getCreatedAt());
        info.setOauthAccounts(
            user.getOauthAccounts().stream().map(oa -> {
                UserInfoResponse.OAuthAccountInfo oaInfo = new UserInfoResponse.OAuthAccountInfo();
                oaInfo.setProvider(oa.getProvider());
                oaInfo.setProviderUserId(oa.getProviderUserId());
                return oaInfo;
            }).toList()
        );
        return ResponseEntity.ok(ApiResponse.success("获取用户信息成功", info));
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
