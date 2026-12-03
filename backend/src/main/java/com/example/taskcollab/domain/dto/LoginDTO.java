package com.example.taskcollab.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 登录请求参数。
 */
@Data
public class LoginDTO {

    /** 登录用户名 */
    @Schema(description = "用户名", example = "admin")
    @NotBlank(message = "用户名不能为空")
    @Size(max = 50, message = "用户名最长50个字符")
    private String username;

    /** 登录密码（明文传输由 HTTPS 保障，服务端仅用于比对不做存储） */
    @Schema(description = "密码", example = "admin123")
    @NotBlank(message = "密码不能为空")
    @Size(max = 64, message = "密码长度超出范围")
    private String password;
}
