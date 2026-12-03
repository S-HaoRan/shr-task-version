package com.example.taskcollab.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.taskcollab.common.BusinessException;
import com.example.taskcollab.common.ErrorCode;
import com.example.taskcollab.common.LoginHelper;
import com.example.taskcollab.common.PageResult;
import com.example.taskcollab.domain.dto.TaskAdminQueryDTO;
import com.example.taskcollab.domain.dto.TaskCreateDTO;
import com.example.taskcollab.domain.dto.TaskQueryDTO;
import com.example.taskcollab.domain.dto.TaskUpdateDTO;
import com.example.taskcollab.domain.entity.Task;
import com.example.taskcollab.enums.TaskPriority;
import com.example.taskcollab.enums.TaskStatus;
import com.example.taskcollab.mapper.TaskMapper;
import com.example.taskcollab.service.TaskService;
import com.example.taskcollab.domain.vo.TaskVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 任务服务实现。
 *
 * 安全要点：
 *  - pageMine 强制拼接 user_id = 当前登录用户，杜绝跨用户读取；
 *  - getDetail/update/delete 先校验任务归属（owner 校验），非本人直接抛 FORBIDDEN；
 *  - 更新/删除时先按 id 查出记录再比对 userId，避免「猜测ID批量改」的越权。
 */
@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskMapper taskMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(TaskCreateDTO dto) {
        Task task = new Task();
        BeanUtils.copyProperties(dto, task);
        // userId 由服务端根据登录态写入，绝不信任前端传入，防止伪造归属
        task.setUserId(LoginHelper.getUserId());
        taskMapper.insert(task);
        return task.getId();
    }

    @Override
    public PageResult<TaskVO> pageMine(TaskQueryDTO query) {
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<Task>()
                // 关键：数据隔离，只查自己的
                .eq(Task::getUserId, LoginHelper.getUserId())
                .eq(query.getStatus() != null, Task::getStatus, query.getStatus())
                .eq(query.getPriority() != null, Task::getPriority, query.getPriority())
                .like(query.getKeyword() != null && !query.getKeyword().isBlank(),
                        Task::getTitle, query.getKeyword());

        // 排序字段白名单：仅允许 dueDate / createTime，其余一律回退到 createTime，杜绝注入
        boolean byDueDate = "dueDate".equals(query.getSortField());
        boolean asc = query.isAsc();
        if (byDueDate) {
            wrapper.orderBy(true, asc, Task::getDueDate);
        } else {
            wrapper.orderBy(true, asc, Task::getCreateTime);
        }
        // 次级排序：同值时按 id 倒序，保证分页稳定
        wrapper.orderByDesc(Task::getId);

        Page<Task> page = taskMapper.selectPage(query.toPage(), wrapper);
        List<TaskVO> records = page.getRecords().stream().map(this::toVO).toList();
        return new PageResult<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public TaskVO getDetail(Long id) {
        Task task = loadOwnedOrThrow(id);
        return toVO(task);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, TaskUpdateDTO dto) {
        Task task = loadOwnedOrThrow(id);
        // 仅覆盖业务字段，userId 不可被改动
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setDueDate(dto.getDueDate());
        task.setPriority(dto.getPriority());
        task.setStatus(dto.getStatus());
        taskMapper.updateById(task);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Task task = loadOwnedOrThrow(id);
        // 逻辑删除（@TableLogic）
        taskMapper.deleteById(task.getId());
    }

    @Override
    public PageResult<TaskVO> pageAll(TaskAdminQueryDTO query) {
        IPage<TaskVO> page = new Page<>(query.getPage(), query.getSize());
        IPage<TaskVO> result = taskMapper.selectAdminTaskPage(page, query);
        result.getRecords().forEach(this::fillText);
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    /**
     * 加载任务并校验归属：不存在抛 NOT_FOUND；非本人（写操作场景）抛 FORBIDDEN。
     *
     * @param allowAdmin 是否允许管理员越过归属校验（详情查询允许，写操作不允许）
     */
    private Task loadOwnedOrThrow(Long id, boolean allowAdmin) {
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(ErrorCode.TASK_NOT_FOUND);
        }
        boolean owner = task.getUserId().equals(LoginHelper.getUserId());
        if (!owner && !(allowAdmin && LoginHelper.isAdmin())) {
            throw new BusinessException(ErrorCode.TASK_FORBIDDEN);
        }
        return task;
    }

    private Task loadOwnedOrThrow(Long id) {
        return loadOwnedOrThrow(id, false);
    }

    private TaskVO toVO(Task task) {
        TaskVO vo = new TaskVO();
        BeanUtils.copyProperties(task, vo);
        fillText(vo);
        return vo;
    }

    /** 依据枚举补充中文文案，保证前后端展示一致 */
    private void fillText(TaskVO vo) {
        if (vo.getPriority() != null) {
            vo.setPriorityText(TaskPriority.of(vo.getPriority()).getDesc());
        }
        if (vo.getStatus() != null) {
            vo.setStatusText(TaskStatus.of(vo.getStatus()).getDesc());
        }
    }
}
