package com.example.taskcollab.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.taskcollab.common.BusinessException;
import com.example.taskcollab.common.ErrorCode;
import com.example.taskcollab.common.LoginHelper;
import com.example.taskcollab.common.PageResult;
import com.example.taskcollab.domain.dto.UserQueryDTO;
import com.example.taskcollab.domain.entity.SysUser;
import com.example.taskcollab.domain.entity.Task;
import com.example.taskcollab.enums.RoleType;
import com.example.taskcollab.enums.TaskStatus;
import com.example.taskcollab.mapper.SysUserMapper;
import com.example.taskcollab.mapper.TaskMapper;
import com.example.taskcollab.service.UserService;
import com.example.taskcollab.domain.vo.UserDetailVO;
import com.example.taskcollab.domain.vo.UserStatVO;
import com.example.taskcollab.domain.vo.UserTaskStat;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理端用户服务实现。
 *
 * 设计要点：
 *  - pageUserStats 先用一条 group-by 聚合查询拿到「每个用户的任务总数/完成数」映射，
 *    再在内存中按用户拼装，避免逐个用户 count 造成的 N+1 查询；
 *  - 完成率保留两位小数，除数为 0 时返回 0，防止除零异常；
 *  - changeStatus 禁止管理员禁用当前登录的自己，避免把自己踢出系统后无人可管理。
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final SysUserMapper userMapper;
    private final TaskMapper taskMapper;

    /** 注册时间展示格式 */
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public PageResult<UserStatVO> pageUserStats(UserQueryDTO query) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .and(query.getKeyword() != null && !query.getKeyword().isBlank(),
                        w -> w.like(SysUser::getUsername, query.getKeyword())
                                .or().like(SysUser::getNickname, query.getKeyword()))
                .eq(query.getStatus() != null, SysUser::getStatus, query.getStatus())
                .eq(query.getRole() != null && !query.getRole().isBlank(), SysUser::getRole, query.getRole())
                .orderByAsc(SysUser::getId);

        Page<SysUser> page = userMapper.selectPage(query.toPage(), wrapper);

        // 一次性取出全站任务统计，转成 userId -> stat 的映射，避免逐个用户查询造成 N+1
        Map<Long, UserTaskStat> statMap = taskMapper.selectAllUserTaskStats().stream()
                .collect(Collectors.toMap(UserTaskStat::getUserId, s -> s));

        List<UserStatVO> records = page.getRecords().stream().map(u -> {
            UserStatVO vo = new UserStatVO();
            vo.setUserId(u.getId());
            vo.setUsername(u.getUsername());
            vo.setNickname(u.getNickname());
            vo.setRole(u.getRole());
            vo.setStatus(u.getStatus());
            UserTaskStat stat = statMap.get(u.getId());
            long total = stat == null || stat.getTotal() == null ? 0L : stat.getTotal();
            long completed = stat == null || stat.getCompleted() == null ? 0L : stat.getCompleted();
            vo.setTotal(total);
            vo.setCompleted(completed);
            vo.setCompletionRate(calcRate(completed, total));
            return vo;
        }).toList();

        return new PageResult<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public UserDetailVO getUserDetail(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        // 仅统计该用户的任务：@TableLogic 会自动过滤已删除记录
        long total = taskMapper.selectCount(new LambdaQueryWrapper<Task>()
                .eq(Task::getUserId, userId));
        long completed = taskMapper.selectCount(new LambdaQueryWrapper<Task>()
                .eq(Task::getUserId, userId)
                .eq(Task::getStatus, TaskStatus.DONE.getCode()));

        UserDetailVO vo = new UserDetailVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setRole(user.getRole());
        vo.setRoleText(RoleType.ADMIN.getCode().equals(user.getRole())
                ? RoleType.ADMIN.getDesc() : RoleType.USER.getDesc());
        vo.setStatus(user.getStatus());
        vo.setStatusText(user.getStatus() != null && user.getStatus() == 1 ? "正常" : "禁用");
        vo.setCreateTime(user.getCreateTime() == null ? null : user.getCreateTime().format(DT));
        vo.setTotal(total);
        vo.setCompleted(completed);
        vo.setCompletionRate(calcRate(completed, total));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long userId, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "状态取值非法");
        }
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        // 防止管理员误禁用自己导致系统失去唯一管理入口
        if (status == 0 && userId.equals(LoginHelper.getUserId())) {
            throw new BusinessException(ErrorCode.CANNOT_DISABLE_SELF);
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    /** 完成率 = 已完成 / 总数 * 100，保留两位小数；total 为 0 时返回 0 */
    private double calcRate(long completed, long total) {
        if (total <= 0) {
            return 0d;
        }
        return BigDecimal.valueOf(completed * 100.0 / total)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
