package com.example.taskcollab.service;

import com.example.taskcollab.common.PageResult;
import com.example.taskcollab.domain.dto.TaskAdminQueryDTO;
import com.example.taskcollab.domain.dto.TaskCreateDTO;
import com.example.taskcollab.domain.dto.TaskQueryDTO;
import com.example.taskcollab.domain.dto.TaskUpdateDTO;
import com.example.taskcollab.domain.vo.TaskVO;

/**
 * 任务服务：普通用户的增删改查 + 管理端全站任务查询。
 */
public interface TaskService {

    /** 当前登录用户创建任务 */
    Long create(TaskCreateDTO dto);

    /** 当前登录用户分页查询自己的任务（状态/优先级筛选 + 关键词搜索） */
    PageResult<TaskVO> pageMine(TaskQueryDTO query);

    /** 查询任务详情（含归属校验，防止越权读取他人任务） */
    TaskVO getDetail(Long id);

    /** 更新任务（含归属校验） */
    void update(Long id, TaskUpdateDTO dto);

    /** 删除任务（含归属校验） */
    void delete(Long id);

    /** 管理端：全站任务分页（按用户/状态筛选） */
    PageResult<TaskVO> pageAll(TaskAdminQueryDTO query);
}
