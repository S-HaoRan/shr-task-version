package com.example.taskcollab.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端用户任务统计视图。
 */
@Data
public class UserStatVO {

    private Long userId;
    private String username;
    private String nickname;

    @Schema(description = "角色：USER/ADMIN")
    private String role;

    @Schema(description = "账号状态：0-禁用 1-正常")
    private Integer status;

    @Schema(description = "任务总数")
    private Long total;

    @Schema(description = "已完成数")
    private Long completed;

    @Schema(description = "完成率，0-100 的百分比，保留两位小数")
    private Double completionRate;
}
