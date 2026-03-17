package com.zmhspec.controller;

import com.zmhspec.dto.*;
import com.zmhspec.entity.User;
import com.zmhspec.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<PageResult<AdminUserResponse>>> listUsers(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        PageRequest pageRequest = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.ASC, "id"));

        Page<User> userPage;
        if (keyword == null || keyword.isBlank()) {
            userPage = userRepository.findAllActive(pageRequest);
        } else {
            userPage = userRepository.searchUsers(keyword, pageRequest);
        }

        List<AdminUserResponse> items = userPage.getContent().stream().map(this::toAdminUserResponse).toList();
        PageResult<AdminUserResponse> result = new PageResult<>(items, userPage.getTotalElements(), page, size);

        return ResponseEntity.ok(ApiResponse.success("获取用户列表成功", result));
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<ApiResponse<Void>> updateRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRoleRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));

        if ("deleted".equals(user.getStatus())) {
            throw new IllegalArgumentException("无法修改已注销账号的角色");
        }

        user.setRole(request.getRole());
        userRepository.save(user);
        return ResponseEntity.ok(ApiResponse.success("角色更新成功"));
    }

    @PutMapping("/users/{id}/status")
    public ResponseEntity<ApiResponse<Void>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));

        if ("deleted".equals(user.getStatus())) {
            throw new IllegalArgumentException("无法修改已注销账号的状态");
        }

        user.setStatus(request.getStatus());
        userRepository.save(user);
        return ResponseEntity.ok(ApiResponse.success("状态更新成功"));
    }

    private AdminUserResponse toAdminUserResponse(User user) {
        AdminUserResponse resp = new AdminUserResponse();
        resp.setId(user.getId());
        resp.setUsername(user.getUsername());
        resp.setEmail(user.getEmail());
        resp.setNickname(user.getNickname());
        resp.setStatus(user.getStatus());
        resp.setRole(user.getRole());
        resp.setCreatedAt(user.getCreatedAt());
        resp.setDeletedAt(user.getDeletedAt());
        return resp;
    }
}
