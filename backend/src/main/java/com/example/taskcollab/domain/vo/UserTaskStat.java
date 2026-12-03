package com.example.taskcollab.domain.vo;

import lombok.Data;

/**
 * 任务统计聚合结果（Mapper 内部投影，供统计服务组装使用）。
 */
@Data
public class UserTaskStat {

    private Long userId;
    /** 任务总数 */
    private Long total;
    /** 已完成数 */
    private Long completed;
}
