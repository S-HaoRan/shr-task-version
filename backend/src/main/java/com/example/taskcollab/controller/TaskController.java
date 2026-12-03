package com.example.taskcollab.controller;

import com.example.taskcollab.common.PageResult;
import com.example.taskcollab.common.Result;
import com.example.taskcollab.domain.dto.TaskCreateDTO;
import com.example.taskcollab.domain.dto.TaskQueryDTO;
import com.example.taskcollab.domain.dto.TaskUpdateDTO;
import com.example.taskcollab.service.TaskService;
import com.example.taskcollab.domain.vo.TaskVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 普通用户任务接口。所有操作均限定在当前登录用户的数据范围内（Service 层强制）。
 */
@Tag(name = "任务管理", description = "当前用户的任务增删改查")
@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @Operation(summary = "创建任务")
    @PostMapping
    public Result<Long> create(@RequestBody @Valid TaskCreateDTO dto) {
        // 归属用户由服务层从登录态写入，前端无需传 userId
        return Result.ok("创建成功", taskService.create(dto));
    }

    @Operation(summary = "我的任务分页列表（支持状态/优先级筛选、标题搜索）")
    @GetMapping
    public Result<PageResult<TaskVO>> list(@Valid TaskQueryDTO query) {
        // 仅返回当前登录用户的任务；查询参数为空表示不限制该筛选条件
        return Result.ok(taskService.pageMine(query));
    }

    @Operation(summary = "任务详情")
    @GetMapping("/{id}")
    public Result<TaskVO> detail(@PathVariable Long id) {
        // 服务层校验任务归属，访问他人任务将返回越权错误
        return Result.ok(taskService.getDetail(id));
    }

    @Operation(summary = "更新任务")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid TaskUpdateDTO dto) {
        // 全量更新业务字段，仅任务所有者可操作
        taskService.update(id, dto);
        return Result.ok("更新成功", null);
    }

    @Operation(summary = "删除任务")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        // 逻辑删除，仅任务所有者可操作
        taskService.delete(id);
        return Result.ok("删除成功", null);
    }
}
