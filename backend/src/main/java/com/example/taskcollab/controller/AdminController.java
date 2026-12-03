package com.example.taskcollab.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.example.taskcollab.common.PageResult;
import com.example.taskcollab.common.Result;
import com.example.taskcollab.domain.dto.TaskAdminQueryDTO;
import com.example.taskcollab.domain.dto.UserQueryDTO;
import com.example.taskcollab.service.TaskService;
import com.example.taskcollab.service.UserService;
import com.example.taskcollab.domain.vo.TaskVO;
import com.example.taskcollab.domain.vo.UserDetailVO;
import com.example.taskcollab.domain.vo.UserStatVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端接口。路径以 /admin 开头，由 Sa-Token 拦截器 + @SaCheckRole 双重保证仅管理员可访问。
 */
@Tag(name = "后台管理", description = "管理员：用户统计、账号启停、全站任务")
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@SaCheckRole("ADMIN")
public class AdminController {

    private final UserService userService;
    private final TaskService taskService;

    @Operation(summary = "用户列表及任务统计（总数/已完成/完成率）")
    @GetMapping("/users")
    public Result<PageResult<UserStatVO>> users(@Valid UserQueryDTO query) {
        // 单次聚合查询全站任务统计后在内存装配，避免 N+1
        return Result.ok(userService.pageUserStats(query));
    }

    @Operation(summary = "查看单个用户详情（基本信息 + 任务统计）")
    @GetMapping("/users/{id}")
    public Result<UserDetailVO> userDetail(@PathVariable Long id) {
        // 管理员可查看任意用户的详细信息
        return Result.ok(userService.getUserDetail(id));
    }

    @Operation(summary = "启用/禁用用户账号")
    @PutMapping("/users/{id}/status")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        // 服务层拦截：不允许禁用当前登录的管理员
        userService.changeStatus(id, status);
        return Result.ok(status == 1 ? "已启用" : "已禁用", null);
    }

    @Operation(summary = "全站任务列表（可按用户/状态筛选）")
    @GetMapping("/tasks")
    public Result<PageResult<TaskVO>> tasks(@Valid TaskAdminQueryDTO query) {
        // 管理端联表查询，返回结果附带所属用户名
        return Result.ok(taskService.pageAll(query));
    }
}
