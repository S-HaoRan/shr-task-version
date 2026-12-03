package com.example.taskcollab.service;

import com.example.taskcollab.common.PageResult;
import com.example.taskcollab.dto.UserQueryDTO;
import com.example.taskcollab.vo.UserStatVO;

/**
 * 管理端用户服务：用户列表 + 任务统计、账号启用/禁用。
 */
public interface UserService {

    /** 分页查询用户及其任务统计（总数、已完成、完成率） */
    PageResult<UserStatVO> pageUserStats(UserQueryDTO query);

    /**
     * 启用/禁用账号。
     *
     * @param userId 目标用户ID
     * @param status 0-禁用 1-启用
     */
    void changeStatus(Long userId, Integer status);
}
