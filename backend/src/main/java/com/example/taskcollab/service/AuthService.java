package com.example.taskcollab.service;

import com.example.taskcollab.domain.dto.LoginDTO;
import com.example.taskcollab.domain.dto.RegisterDTO;
import com.example.taskcollab.domain.vo.LoginVO;
import com.example.taskcollab.domain.vo.UserVO;

/**
 * 认证服务：注册、登录、登出、获取当前登录用户。
 */
public interface AuthService {

    LoginVO login(LoginDTO dto);

    Long register(RegisterDTO dto);

    void logout();

    UserVO getCurrentUser();
}
