package com.example.taskcollab.entity;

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

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属用户ID，用于数据隔离（普通用户只能访问自己的任务） */
    private Long userId;

    private String title;

    private String description;

    /** 截止日期 */
    private LocalDate dueDate;

    /** 优先级：1-高 2-中 3-低 */
    private Integer priority;

    /** 状态：0-待处理 1-进行中 2-已完成 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
