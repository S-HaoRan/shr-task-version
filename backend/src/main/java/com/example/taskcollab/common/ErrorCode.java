package com.example.taskcollab.common;

import lombok.Getter;

/**
 * 业务/系统错误码。
 * code 约定：4xx 客户端相关、5xx 服务端相关、10xxx 业务细分错误。
 */
@Getter
public enum ErrorCode {

    // 通用
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "没有权限访问该资源"),
    NOT_FOUND(404, "请求的资源不存在"),
    SYSTEM_ERROR(500, "系统繁忙，请稍后重试"),

    // 用户/认证
    USERNAME_OR_PASSWORD_ERROR(10001, "用户名或密码错误"),
    USERNAME_EXISTS(10002, "用户名已存在"),
    USER_NOT_FOUND(10003, "用户不存在"),
    USER_DISABLED(10004, "账号已被禁用，请联系管理员"),
    OLD_PASSWORD_ERROR(10005, "原密码不正确"),
    CANNOT_DISABLE_SELF(10006, "不能禁用当前登录的管理员账号"),

    // 任务
    TASK_NOT_FOUND(20001, "任务不存在"),
    TASK_FORBIDDEN(20002, "无权操作他人的任务"),
    INVALID_PRIORITY(20003, "优先级取值非法"),
    INVALID_STATUS(20004, "状态取值非法");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
