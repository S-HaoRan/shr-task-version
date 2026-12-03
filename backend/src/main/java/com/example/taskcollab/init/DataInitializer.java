package com.example.taskcollab.init;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.taskcollab.domain.entity.SysUser;
import com.example.taskcollab.domain.entity.Task;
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
        createTask(admin.getId(), "审阅全站任务统计", "关注完成率偏低的同学并跟进",
                LocalDate.now().plusDays(2), TaskPriority.MEDIUM, TaskStatus.PENDING);
        createTask(admin.getId(), "配置每日数据备份", "MySQL 定时备份与恢复演练",
                LocalDate.now().minusDays(2), TaskPriority.HIGH, TaskStatus.PENDING);
        createTask(admin.getId(), "发布 v1.0 版本说明", "整理更新日志并同步团队",
                LocalDate.now().plusDays(8), TaskPriority.LOW, TaskStatus.DONE);
        createTask(admin.getId(), "制定下周迭代计划", "拆分任务、估算工时并对齐优先级",
                LocalDate.now().plusDays(14), TaskPriority.MEDIUM, TaskStatus.PENDING);
        createTask(admin.getId(), "审阅团队成员任务进度", "汇总各人完成率与阻塞项",
                LocalDate.now().plusDays(2), TaskPriority.MEDIUM, TaskStatus.PROCESSING);
        createTask(admin.getId(), "归档历史项目文档", "统一迁移至知识库并标注废弃",
                LocalDate.now().minusDays(10), TaskPriority.LOW, TaskStatus.DONE);
        createTask(admin.getId(), "组织月度复盘会议", "汇总反馈、输出改进清单",
                LocalDate.now().plusDays(6), TaskPriority.MEDIUM, TaskStatus.PENDING);
        createTask(admin.getId(), "更新系统运维手册", "补充常见故障处理流程",
                LocalDate.now().plusDays(20), TaskPriority.LOW, TaskStatus.PENDING);
        createTask(admin.getId(), "协调跨部门接口对接", "对齐鉴权与数据口径",
                LocalDate.now().plusDays(4), TaskPriority.HIGH, TaskStatus.PROCESSING);
        createTask(admin.getId(), "优化数据库连接池配置", "评估 HikariCP 参数与慢查询",
                LocalDate.now().minusDays(5), TaskPriority.MEDIUM, TaskStatus.DONE);

        // 张三的任务
        createTask(alice.getId(), "编写需求文档", "梳理任务协作系统的功能清单",
                LocalDate.now().plusDays(2), TaskPriority.HIGH, TaskStatus.DONE);
        createTask(alice.getId(), "设计数据库表", "sys_user / biz_task 结构设计",
                LocalDate.now().plusDays(5), TaskPriority.MEDIUM, TaskStatus.PROCESSING);
        createTask(alice.getId(), "前端页面切图", "登录页与任务列表页",
                LocalDate.now().plusDays(7), TaskPriority.LOW, TaskStatus.PENDING);
        createTask(alice.getId(), "补充单元测试", "覆盖 Service 层核心逻辑",
                LocalDate.now().plusDays(10), TaskPriority.MEDIUM, TaskStatus.PENDING);
        createTask(alice.getId(), "修复登录态过期跳转", "token 失效后应跳回登录并保留回跳地址",
                LocalDate.now().minusDays(1), TaskPriority.HIGH, TaskStatus.PROCESSING);
        createTask(alice.getId(), "整理接口文档", "补全 Swagger 注解与示例",
                LocalDate.now().plusDays(4), TaskPriority.LOW, TaskStatus.DONE);
        createTask(alice.getId(), "优化任务列表查询", "为筛选与排序补充联合索引",
                LocalDate.now().plusDays(6), TaskPriority.MEDIUM, TaskStatus.PENDING);
        createTask(alice.getId(), "编写用户操作手册", "面向评审的使用说明",
                LocalDate.now().plusDays(12), TaskPriority.LOW, TaskStatus.PENDING);
        createTask(alice.getId(), "完善用户注册校验", "补上邮箱格式与重复用户名提示",
                LocalDate.now().plusDays(8), TaskPriority.MEDIUM, TaskStatus.PENDING);
        createTask(alice.getId(), "调试数据导出功能", "定位 CSV 中文乱码问题",
                LocalDate.now().plusDays(1), TaskPriority.HIGH, TaskStatus.PROCESSING);
        createTask(alice.getId(), "梳理前端组件复用清单", "抽取通用表单与卡片",
                LocalDate.now().minusDays(3), TaskPriority.LOW, TaskStatus.DONE);
        createTask(alice.getId(), "排查图片上传超时", "分析网关与存储桶配置",
                LocalDate.now().plusDays(9), TaskPriority.MEDIUM, TaskStatus.PENDING);
        createTask(alice.getId(), "编写数据字典文档", "统一表结构与字段口径",
                LocalDate.now().plusDays(15), TaskPriority.LOW, TaskStatus.PENDING);

        // 李四的任务
        createTask(bob.getId(), "接口联调", "与前端联调任务管理接口",
                LocalDate.now().plusDays(4), TaskPriority.HIGH, TaskStatus.PROCESSING);
        createTask(bob.getId(), "撰写部署文档", "README 与运行步骤",
                LocalDate.now().plusDays(6), TaskPriority.LOW, TaskStatus.DONE);
        createTask(bob.getId(), "数据库索引优化", "为高频查询补充联合索引",
                LocalDate.now().plusDays(9), TaskPriority.MEDIUM, TaskStatus.PENDING);
        createTask(bob.getId(), "处理历史遗留越权缺陷", "补齐数据归属校验",
                LocalDate.now().minusDays(3), TaskPriority.HIGH, TaskStatus.DONE);
        createTask(bob.getId(), "接入统一异常告警", "关键错误推送运维群",
                LocalDate.now().plusDays(5), TaskPriority.MEDIUM, TaskStatus.PENDING);
        createTask(bob.getId(), "压测登录接口", "评估并发下的响应时间",
                LocalDate.now().plusDays(7), TaskPriority.LOW, TaskStatus.PROCESSING);
        createTask(bob.getId(), "梳理权限矩阵", "普通用户与管理员可访问范围",
                LocalDate.now().plusDays(3), TaskPriority.MEDIUM, TaskStatus.DONE);
        createTask(bob.getId(), "集成日志链路追踪", "接入 SkyWalking Agent",
                LocalDate.now().plusDays(11), TaskPriority.MEDIUM, TaskStatus.PENDING);
        createTask(bob.getId(), "优化任务列表首屏", "拆分接口、缓存热点数据",
                LocalDate.now().plusDays(3), TaskPriority.HIGH, TaskStatus.PROCESSING);
        createTask(bob.getId(), "灰度发布方案准备", "制定按用户 ID 分桶策略",
                LocalDate.now().plusDays(7), TaskPriority.LOW, TaskStatus.PENDING);
        createTask(bob.getId(), "修复日期时区偏差", "统一按 Asia/Shanghai 处理",
                LocalDate.now().minusDays(1), TaskPriority.MEDIUM, TaskStatus.DONE);
        createTask(bob.getId(), "编写性能监控手册", "指标解读与告警阈值",
                LocalDate.now().plusDays(13), TaskPriority.LOW, TaskStatus.PENDING);

        log.info("种子数据初始化完成：1 管理员 + 2 普通用户 + 37 条任务(每人 12~13 条)");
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
