package com.example.taskcollab.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/**
 * 更新任务请求参数（全量更新业务字段）。
 */
@Data
public class TaskUpdateDTO {

    /** 任务标题，必填（全量更新） */
    @Schema(description = "任务标题", example = "编写需求文档")
    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题最长100个字符")
    private String title;

    /** 任务描述，选填 */
    @Schema(description = "任务描述")
    @Size(max = 2000, message = "描述最长2000个字符")
    private String description;

    /** 截止日期，选填，格式 yyyy-MM-dd */
    @Schema(description = "截止日期 yyyy-MM-dd", example = "2026-12-31")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dueDate;

    /** 优先级：1-高 2-中 3-低，必填 */
    @Schema(description = "优先级：1-高 2-中 3-低", example = "2")
    @NotNull(message = "优先级不能为空")
    @Min(value = 1, message = "优先级取值为1-3")
    @Max(value = 3, message = "优先级取值为1-3")
    private Integer priority;

    /** 状态：0-待处理 1-进行中 2-已完成，编辑时必填 */
    @Schema(description = "状态：0-待处理 1-进行中 2-已完成", example = "1")
    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态取值为0-2")
    @Max(value = 2, message = "状态取值为0-2")
    private Integer status;
}
