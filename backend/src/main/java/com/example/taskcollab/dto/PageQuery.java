package com.example.taskcollab.dto;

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

    @Schema(description = "页码，从1开始", defaultValue = "1")
    @Min(value = 1, message = "页码最小为1")
    private Integer page = 1;

    @Schema(description = "每页条数，最大100", defaultValue = "10")
    @Min(value = 1, message = "每页条数最小为1")
    @Max(value = 100, message = "每页条数最大为100")
    private Integer size = 10;

    public <T> Page<T> toPage() {
        return new Page<>(page, size);
    }
}
