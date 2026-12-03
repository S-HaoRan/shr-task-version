package com.example.taskcollab.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 对外暴露的用户信息，不包含密码字段。
 */
@Data
public class UserVO {

    /** 用户ID */
    private Long id;
    /** 登录用户名 */
    private String username;
    /** 昵称/显示名 */
    private String nickname;
    /** 邮箱 */
    private String email;

    /** 角色编码：USER/ADMIN */
    @Schema(description = "角色：USER/ADMIN")
    private String role;

    /** 角色中文名，用于前端直接展示 */
    @Schema(description = "角色中文名")
    private String roleText;

    /** 账号状态：0-禁用 1-正常 */
    @Schema(description = "账号状态：0-禁用 1-正常")
    private Integer status;

    /** 创建时间（已格式化为 yyyy-MM-dd HH:mm:ss） */
    private String createTime;
}
