package com.example.taskcollab.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理端「全站任务」查询条件：按用户、状态筛选 + 标题搜索 + 分页。
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskAdminQueryDTO extends PageQuery {

    /** 按指定用户筛选其任务，为空表示不限用户（全站） */
    @Schema(description = "按用户ID筛选，不传表示全部用户")
    private Long userId;

    /** 按状态筛选，为空表示不限 */
    @Schema(description = "状态：0-待处理 1-进行中 2-已完成，不传表示全部")
    private Integer status;

    /** 按优先级筛选，为空表示不限 */
    @Schema(description = "优先级：1-高 2-中 3-低，不传表示全部")
    private Integer priority;

    /** 标题关键词，模糊匹配，为空表示不限 */
    @Schema(description = "标题关键词（模糊匹配）")
    private String keyword;
}
