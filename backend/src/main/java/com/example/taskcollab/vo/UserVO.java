package com.example.taskcollab.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 对外暴露的用户信息，不包含密码字段。
 */
@Data
public class UserVO {

    private Long id;
    private String username;
    private String nickname;
    private String email;

    @Schema(description = "角色：USER/ADMIN")
    private String role;

    @Schema(description = "角色中文名")
    private String roleText;

    @Schema(description = "账号状态：0-禁用 1-正常")
    private Integer status;

    private String createTime;
}
