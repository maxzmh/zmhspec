package com.zmhspec.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminUserResponse {
    private Long id;
    private String username;
    private String email;
    private String nickname;
    private String status;
    private String role;
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;
}
