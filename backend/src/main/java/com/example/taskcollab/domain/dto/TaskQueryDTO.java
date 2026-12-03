package com.example.taskcollab.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 「我的任务」列表查询条件：按状态、优先级筛选 + 标题关键词搜索 + 分页。
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskQueryDTO extends PageQuery {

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
