package com.zmhspec.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

@Data
public class UpdateProfileRequest {

    @Size(max = 50, message = "昵称最多50个字符")
    private String nickname;

    @URL(message = "头像链接格式不正确")
    @Size(max = 500, message = "头像链接最多500个字符")
    private String avatarUrl;
}
