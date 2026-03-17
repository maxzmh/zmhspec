package com.zmhspec.dto;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UpdateRoleRequest {
    @Pattern(regexp = "^(user|admin)$", message = "角色只能是 user 或 admin")
    private String role;
}
