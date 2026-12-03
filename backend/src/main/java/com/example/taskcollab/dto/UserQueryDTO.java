package com.example.taskcollab.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理端「用户列表」查询条件。
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserQueryDTO extends PageQuery {

    @Schema(description = "用户名/昵称关键词（模糊匹配）")
    private String keyword;

    @Schema(description = "账号状态：0-禁用 1-正常，不传表示全部")
    private Integer status;

    @Schema(description = "角色：USER/ADMIN，不传表示全部")
    private String role;
}
