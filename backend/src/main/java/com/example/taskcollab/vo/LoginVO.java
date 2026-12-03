package com.example.taskcollab.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 登录成功返回：token + 当前用户信息。
 */
@Data
public class LoginVO {

    @Schema(description = "Sa-Token 令牌，前端放入请求头 Authorization")
    private String token;

    @Schema(description = "令牌对应的请求头名称")
    private String tokenName;

    @Schema(description = "登录用户信息")
    private UserVO user;
}
