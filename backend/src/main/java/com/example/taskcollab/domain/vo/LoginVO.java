package com.example.taskcollab.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 登录成功返回：token + 当前用户信息。
 */
@Data
public class LoginVO {

    /** 令牌字符串（前端存入 localStorage 并放入请求头 Authorization） */
    @Schema(description = "Sa-Token 令牌，前端放入请求头 Authorization")
    private String token;

    /** 令牌在请求头中的名称，固定为 Authorization */
    @Schema(description = "令牌对应的请求头名称")
    private String tokenName;

    /** 登录用户基本信息（不含密码） */
    @Schema(description = "登录用户信息")
    private UserVO user;
}
