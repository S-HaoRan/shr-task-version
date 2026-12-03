package com.example.taskcollab.config;

import cn.dev33.satoken.stp.StpInterface;
import cn.dev33.satoken.stp.StpUtil;
import com.example.taskcollab.common.Constants;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Sa-Token 权限数据源：告诉框架某个登录用户拥有哪些「角色」。
 * checkRole("ADMIN") 会回调本类的 getRoleList。
 */
@Component
public class StpInterfaceImpl implements StpInterface {

    /**
     * 本项目仅使用角色粒度控制，未细化到权限码，返回空列表即可。
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return new ArrayList<>();
    }

    /**
     * 返回登录用户的角色列表：从 Sa-Token 会话中取出登录时写入的角色，供 checkRole 判定。
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        Object role = StpUtil.getSessionByLoginId(loginId).get(Constants.SESSION_ROLE);
        if (role == null) {
            return Collections.emptyList();
        }
        return Collections.singletonList(role.toString());
    }
}
