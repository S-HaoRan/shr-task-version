package com.example.taskcollab.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端用户任务统计视图。
 */
@Data
public class UserStatVO {

    /** 用户ID */
    private Long userId;
    /** 登录用户名 */
    private String username;
    /** 昵称/显示名 */
    private String nickname;

    /** 角色：USER/ADMIN */
    @Schema(description = "角色：USER/ADMIN")
    private String role;

    /** 账号状态：0-禁用 1-正常 */
    @Schema(description = "账号状态：0-禁用 1-正常")
    private Integer status;

    /** 该用户的任务总数 */
    @Schema(description = "任务总数")
    private Long total;

    /** 该用户已完成的任务数 */
    @Schema(description = "已完成数")
    private Long completed;

    /** 完成率 = 已完成/总数*100，保留两位小数 */
    @Schema(description = "完成率，0-100 的百分比，保留两位小数")
    private Double completionRate;
}
