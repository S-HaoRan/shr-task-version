package com.example.taskcollab.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 任务信息返回对象。
 */
@Data
public class TaskVO {

    /** 任务ID */
    private Long id;
    /** 所属用户ID */
    private Long userId;

    /** 所属用户名（管理端列表展示用） */
    @Schema(description = "所属用户名（管理端列表展示用）")
    private String username;

    /** 任务标题 */
    private String title;
    /** 任务描述 */
    private String description;

    /** 截止日期（序列化为 yyyy-MM-dd） */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dueDate;

    /** 优先级编码：1-高 2-中 3-低 */
    @Schema(description = "优先级：1-高 2-中 3-低")
    private Integer priority;

    /** 优先级中文名，由后端按枚举填充 */
    @Schema(description = "优先级中文名")
    private String priorityText;

    /** 状态编码：0-待处理 1-进行中 2-已完成 */
    @Schema(description = "状态：0-待处理 1-进行中 2-已完成")
    private Integer status;

    /** 状态中文名，由后端按枚举填充 */
    @Schema(description = "状态中文名")
    private String statusText;

    /** 创建时间（序列化为 yyyy-MM-dd HH:mm:ss） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
