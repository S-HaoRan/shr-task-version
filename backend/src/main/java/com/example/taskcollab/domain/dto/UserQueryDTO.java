package com.example.taskcollab.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理端「用户列表」查询条件。
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserQueryDTO extends PageQuery {

    /** 用户名或昵称关键词，模糊匹配，为空表示不限 */
    @Schema(description = "用户名/昵称关键词（模糊匹配）")
    private String keyword;

    /** 按账号状态筛选，为空表示不限 */
    @Schema(description = "账号状态：0-禁用 1-正常，不传表示全部")
    private Integer status;

    /** 按角色筛选，为空表示不限 */
    @Schema(description = "角色：USER/ADMIN，不传表示全部")
    private String role;
}
