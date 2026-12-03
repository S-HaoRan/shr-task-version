package com.example.taskcollab.common;

/**
 * 全局常量。
 */
public interface Constants {

    /** 角色：普通用户 */
    String ROLE_USER = "USER";
    /** 角色：管理员 */
    String ROLE_ADMIN = "ADMIN";

    /** Sa-Token 会话中存放 userId 的 key */
    String SESSION_USER_ID = "userId";
    /** Sa-Token 会话中存放 username 的 key */
    String SESSION_USERNAME = "username";
    /** Sa-Token 会话中存放 role 的 key */
    String SESSION_ROLE = "role";
}
