package com.example.taskcollab.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 注册请求参数。出于安全考虑，注册接口只能创建普通用户，管理员由种子数据提供。
 */
@Data
public class RegisterDTO {

    /** 用户名，需满足 4-20 位字母/数字/下划线，全局唯一 */
    @Schema(description = "用户名（4-20位字母/数字/下划线）", example = "zhangsan")
    @NotBlank(message = "用户名不能为空")
    @Pattern(regexp = "^[A-Za-z0-9_]{4,20}$", message = "用户名需为4-20位字母、数字或下划线")
    private String username;

    /** 明文密码，服务层用 BCrypt 加密后入库 */
    @Schema(description = "密码（6-32位）", example = "user123")
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度需在6-32位之间")
    private String password;

    /** 昵称，选填，为空时默认取用户名 */
    @Schema(description = "昵称", example = "张三")
    @Size(max = 50, message = "昵称最长50个字符")
    private String nickname;

    /** 邮箱，选填，需符合邮箱格式 */
    @Schema(description = "邮箱", example = "zhangsan@example.com")
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱最长100个字符")
    private String email;
}
