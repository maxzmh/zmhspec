package com.zmhspec.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class UserInfoResponse {
    private Long id;
    private String username;
    private String email;
    private String nickname;
    private String avatarUrl;
    private boolean hasPassword;
    private String role;
    private LocalDateTime createdAt;
    private List<OAuthAccountInfo> oauthAccounts;

    @Data
    public static class OAuthAccountInfo {
        private String provider;
        private String providerUserId;
    }
}
