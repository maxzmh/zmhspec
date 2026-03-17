package com.zmhspec.dto;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UpdateStatusRequest {
    @Pattern(regexp = "^(active|disabled)$", message = "状态只能是 active 或 disabled")
    private String status;
}
