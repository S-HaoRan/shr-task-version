package com.example.taskcollab.domain.dto;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 分页查询基类，统一 page/size 参数并限制上限，防止全量拉取。
 */
@Data
public class PageQuery {

    /** 当前页码，从 1 开始 */
    @Schema(description = "页码，从1开始", defaultValue = "1")
    @Min(value = 1, message = "页码最小为1")
    private Integer page = 1;

    /** 每页条数，最大 100，防止一次拉取过多数据 */
    @Schema(description = "每页条数，最大100", defaultValue = "10")
    @Min(value = 1, message = "每页条数最小为1")
    @Max(value = 100, message = "每页条数最大为100")
    private Integer size = 10;

    /** 排序字段，取值由各查询的服务层白名单校验；为空表示使用默认排序 */
    @Schema(description = "排序字段，如 createTime / dueDate；为空表示默认排序")
    private String sortField;

    /** 排序方向：asc 升序 / desc 降序，默认降序 */
    @Schema(description = "排序方向：asc-升序 desc-降序，默认desc", defaultValue = "desc")
    private String sortOrder;

    /** 是否为升序：sortOrder 为 asc（忽略大小写）时返回 true，否则默认降序 */
    public boolean isAsc() {
        return "asc".equalsIgnoreCase(sortOrder);
    }

    /** 转换为 MyBatis-Plus 分页对象，供 Mapper 使用 */
    public <T> Page<T> toPage() {
        return new Page<>(page, size);
    }
}
