package com.example.taskcollab.init;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.taskcollab.entity.SysUser;
import com.example.taskcollab.entity.Task;
import com.example.taskcollab.enums.RoleType;
import com.example.taskcollab.enums.TaskPriority;
import com.example.taskcollab.enums.TaskStatus;
import com.example.taskcollab.mapper.SysUserMapper;
import com.example.taskcollab.mapper.TaskMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 种子数据初始化：仅当用户表为空时写入，保证幂等、可重复启动。
 *
 * 密码在运行时用 BCrypt 现场加密，因此默认账号密码为明文可知的：
 *   admin / admin123 （管理员）
 *   alice / user123  （普通用户）
 *   bob   / user123  （普通用户）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final SysUserMapper userMapper;
    private final TaskMapper taskMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<>());
        if (count != null && count > 0) {
            log.info("检测到已有用户数据，跳过种子数据初始化");
            return;
        }
        log.info("初始化种子数据 ...");

        SysUser admin = createUser("admin", "admin123", "系统管理员", "admin@example.com", RoleType.ADMIN);
        SysUser alice = createUser("alice", "user123", "张三", "alice@example.com", RoleType.USER);
        SysUser bob = createUser("bob", "user123", "李四", "bob@example.com", RoleType.USER);

        // 管理员的任务
        createTask(admin.getId(), "上线前安全检查", "核对密码加密、越权、注入等风险项",
                LocalDate.now().plusDays(3), TaskPriority.HIGH, TaskStatus.PROCESSING);
        createTask(admin.getId(), "整理验收账号", "为评审准备管理员/普通用户账号",
                LocalDate.now().plusDays(1), TaskPriority.MEDIUM, TaskStatus.DONE);

        // 张三的任务
        createTask(alice.getId(), "编写需求文档", "梳理任务协作系统的功能清单",
                LocalDate.now().plusDays(2), TaskPriority.HIGH, TaskStatus.DONE);
        createTask(alice.getId(), "设计数据库表", "sys_user / biz_task 结构设计",
                LocalDate.now().plusDays(5), TaskPriority.MEDIUM, TaskStatus.PROCESSING);
        createTask(alice.getId(), "前端页面切图", "登录页与任务列表页",
                LocalDate.now().plusDays(7), TaskPriority.LOW, TaskStatus.PENDING);
        createTask(alice.getId(), "补充单元测试", "覆盖 Service 层核心逻辑",
                LocalDate.now().plusDays(10), TaskPriority.MEDIUM, TaskStatus.PENDING);

        // 李四的任务
        createTask(bob.getId(), "接口联调", "与前端联调任务管理接口",
                LocalDate.now().plusDays(4), TaskPriority.HIGH, TaskStatus.PROCESSING);
        createTask(bob.getId(), "撰写部署文档", "README 与运行步骤",
                LocalDate.now().plusDays(6), TaskPriority.LOW, TaskStatus.DONE);
        createTask(bob.getId(), "数据库索引优化", "为高频查询补充联合索引",
                LocalDate.now().plusDays(9), TaskPriority.MEDIUM, TaskStatus.PENDING);

        log.info("种子数据初始化完成：1 管理员 + 2 普通用户 + 9 条任务");
    }

    private SysUser createUser(String username, String rawPwd, String nickname,
                               String email, RoleType role) {
        SysUser u = new SysUser();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode(rawPwd));
        u.setNickname(nickname);
        u.setEmail(email);
        u.setRole(role.getCode());
        u.setStatus(1);
        userMapper.insert(u);
        return u;
    }

    private void createTask(Long userId, String title, String desc, LocalDate due,
                            TaskPriority priority, TaskStatus status) {
        Task t = new Task();
        t.setUserId(userId);
        t.setTitle(title);
        t.setDescription(desc);
        t.setDueDate(due);
        t.setPriority(priority.getCode());
        t.setStatus(status.getCode());
        taskMapper.insert(t);
    }
}
