package com.example.taskcollab.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.taskcollab.domain.dto.TaskAdminQueryDTO;
import com.example.taskcollab.domain.entity.Task;
import com.example.taskcollab.domain.vo.TaskVO;
import com.example.taskcollab.domain.vo.UserTaskStat;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 任务数据访问层。
 */
@Mapper
public interface TaskMapper extends BaseMapper<Task> {

    /**
     * 全站按用户聚合的任务统计（总数、已完成数）。
     * 单次 group by 查询，避免管理端统计出现 N+1。
     */
    @Select("SELECT user_id AS userId, " +
            "COUNT(*) AS total, " +
            "SUM(CASE WHEN status = 2 THEN 1 ELSE 0 END) AS completed " +
            "FROM biz_task WHERE deleted = 0 GROUP BY user_id")
    List<UserTaskStat> selectAllUserTaskStats();

    /**
     * 管理端全站任务分页（关联用户名，支持按用户/状态/关键词筛选）。
     * SQL 见 resources/mapper/TaskMapper.xml。
     */
    IPage<TaskVO> selectAdminTaskPage(IPage<TaskVO> page, @Param("q") TaskAdminQueryDTO query);
}
