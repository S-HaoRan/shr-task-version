package com.example.taskcollab.vo;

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

    private Long id;
    private Long userId;

    @Schema(description = "所属用户名（管理端列表展示用）")
    private String username;

    private String title;
    private String description;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dueDate;

    @Schema(description = "优先级：1-高 2-中 3-低")
    private Integer priority;

    @Schema(description = "优先级中文名")
    private String priorityText;

    @Schema(description = "状态：0-待处理 1-进行中 2-已完成")
    private Integer status;

    @Schema(description = "状态中文名")
    private String statusText;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
