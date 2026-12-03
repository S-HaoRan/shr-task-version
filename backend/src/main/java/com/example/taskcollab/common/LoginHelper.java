package com.example.taskcollab.common;

import cn.dev33.satoken.stp.StpUtil;

/**
 * 登录上下文工具：从 Sa-Token 会话中读取当前登录用户信息。
 */
public final class LoginHelper {

    private LoginHelper() {
    }

    public static Long getUserId() {
        Object v = StpUtil.getSession().get(Constants.SESSION_USER_ID);
        if (v == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        return Long.valueOf(v.toString());
    }

    public static String getUsername() {
        Object v = StpUtil.getSession().get(Constants.SESSION_USERNAME);
        return v == null ? null : v.toString();
    }

    public static String getRole() {
        Object v = StpUtil.getSession().get(Constants.SESSION_ROLE);
        return v == null ? null : v.toString();
    }

    public static boolean isAdmin() {
        return Constants.ROLE_ADMIN.equals(getRole());
    }
}
