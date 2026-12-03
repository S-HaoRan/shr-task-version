package com.example.taskcollab.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端「用户详情」视图：在用户基本信息基础上附带其任务统计，供管理员查看单个用户。
 * 不包含密码等敏感字段。
 */
@Data
public class UserDetailVO {

    /** 用户ID */
    @Schema(description = "用户ID")
    private Long userId;

    /** 登录用户名 */
    @Schema(description = "登录用户名")
    private String username;

    /** 昵称/显示名 */
    @Schema(description = "昵称/显示名")
    private String nickname;

    /** 邮箱 */
    @Schema(description = "邮箱")
    private String email;

    /** 角色编码：USER/ADMIN */
    @Schema(description = "角色：USER/ADMIN")
    private String role;

    /** 角色中文名，用于前端直接展示 */
    @Schema(description = "角色中文名")
    private String roleText;

    /** 账号状态：0-禁用 1-正常 */
    @Schema(description = "账号状态：0-禁用 1-正常")
    private Integer status;

    /** 状态中文名 */
    @Schema(description = "状态中文名")
    private String statusText;

    /** 注册时间（已格式化为 yyyy-MM-dd HH:mm:ss） */
    @Schema(description = "注册时间")
    private String createTime;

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
