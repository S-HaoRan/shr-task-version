package com.example.taskcollab.controller;

import com.example.taskcollab.common.Result;
import com.example.taskcollab.domain.dto.LoginDTO;
import com.example.taskcollab.domain.dto.RegisterDTO;
import com.example.taskcollab.service.AuthService;
import com.example.taskcollab.domain.vo.LoginVO;
import com.example.taskcollab.domain.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证相关接口。login/register 为公共接口，其余需登录（拦截器保证）。
 */
@Tag(name = "认证管理", description = "注册、登录、登出、当前用户")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginDTO dto) {
        // 校验通过后由 Sa-Token 生成并返回 token
        return Result.ok(authService.login(dto));
    }

    @Operation(summary = "用户注册（仅创建普通用户）")
    @PostMapping("/register")
    public Result<Long> register(@RequestBody @Valid RegisterDTO dto) {
        // 密码在服务层 BCrypt 加密后入库，返回新用户ID
        return Result.ok("注册成功", authService.register(dto));
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result<Void> logout() {
        // 销毁当前会话；前端另需清除本地 token
        authService.logout();
        return Result.ok();
    }

    @Operation(summary = "获取当前登录用户信息")
    @GetMapping("/me")
    public Result<UserVO> currentUser() {
        // 依据登录态返回用户信息，用于刷新页面后恢复用户态
        return Result.ok(authService.getCurrentUser());
    }
}
