package com.example.taskcollab.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 任务实体，对应表 biz_task。
 */
@Data
@TableName("biz_task")
public class Task {

    /** 主键，数据库自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属用户ID，用于数据隔离（普通用户只能访问自己的任务） */
    private Long userId;

    /** 任务标题 */
    private String title;

    /** 任务描述（可空） */
    private String description;

    /** 截止日期 */
    private LocalDate dueDate;

    /** 优先级：1-高 2-中 3-低 */
    private Integer priority;

    /** 状态：0-待处理 1-进行中 2-已完成 */
    private Integer status;

    /** 创建时间，插入时自动填充 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间，插入与更新时自动填充 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除标记：0-未删 1-已删，查询自动过滤 */
    @TableLogic
    private Integer deleted;
}
