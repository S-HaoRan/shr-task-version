package com.example.taskcollab.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.taskcollab.common.BusinessException;
import com.example.taskcollab.common.Constants;
import com.example.taskcollab.common.ErrorCode;
import com.example.taskcollab.common.LoginHelper;
import com.example.taskcollab.domain.dto.LoginDTO;
import com.example.taskcollab.domain.dto.RegisterDTO;
import com.example.taskcollab.domain.entity.SysUser;
import com.example.taskcollab.enums.RoleType;
import com.example.taskcollab.mapper.SysUserMapper;
import com.example.taskcollab.service.AuthService;
import com.example.taskcollab.domain.vo.LoginVO;
import com.example.taskcollab.domain.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;

/**
 * 认证服务实现。
 *
 * 设计要点：
 *  - 密码仅以 BCrypt 密文存储，登录时用 passwordEncoder.matches 校验，明文永不落库；
 *  - 登录成功后调用 StpUtil.login 生成 token，并把 userId/username/role 写入 Sa-Token 会话，
 *    后续请求通过会话读取当前用户，避免前端传 userId 造成的伪造；
 *  - 登录失败对「用户不存在」与「密码错误」返回统一提示，防止账号枚举；
 *  - 注册强制为普通用户角色（USER），管理员账号仅由种子数据初始化产生。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public LoginVO login(LoginDTO dto) {
        SysUser user = userMapper.selectByUsername(dto.getUsername());
        // 统一返回「用户名或密码错误」，避免枚举出「用户是否存在」，降低账号探测风险
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.USERNAME_OR_PASSWORD_ERROR);
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(ErrorCode.USER_DISABLED);
        }

        // 建立 Sa-Token 会话，登录ID 使用用户ID（Long）
        StpUtil.login(user.getId());
        StpUtil.getSession().set(Constants.SESSION_USER_ID, user.getId());
        StpUtil.getSession().set(Constants.SESSION_USERNAME, user.getUsername());
        StpUtil.getSession().set(Constants.SESSION_ROLE, user.getRole());

        LoginVO vo = new LoginVO();
        vo.setToken(StpUtil.getTokenValue());
        vo.setTokenName(StpUtil.getTokenName());
        vo.setUser(toVO(user));
        log.info("用户登录成功: {}", user.getUsername());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long register(RegisterDTO dto) {
        // 用户名唯一性校验
        Long exists = userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername()));
        if (exists != null && exists > 0) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTS);
        }

        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword())); // BCrypt 加密存储
        user.setNickname(dto.getNickname() == null || dto.getNickname().isBlank()
                ? dto.getUsername() : dto.getNickname());
        user.setEmail(dto.getEmail());
        // 注册强制为普通用户，杜绝越权自封管理员
        user.setRole(RoleType.USER.getCode());
        user.setStatus(1);
        userMapper.insert(user);
        log.info("新用户注册: {}", user.getUsername());
        return user.getId();
    }

    /** 登出：销毁当前 Sa-Token 会话 */
    @Override
    public void logout() {
        StpUtil.logout();
    }

    /** 获取当前登录用户信息（依据登录态中的 userId 查库，用于刷新后恢复用户态） */
    @Override
    public UserVO getCurrentUser() {
        SysUser user = userMapper.selectById(LoginHelper.getUserId());
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        return toVO(user);
    }

    /** SysUser -> UserVO，剥离密码等敏感字段 */
    private UserVO toVO(SysUser user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo, "createTime");
        RoleType role = RoleType.ADMIN.getCode().equals(user.getRole()) ? RoleType.ADMIN : RoleType.USER;
        vo.setRoleText(role.getDesc());
        vo.setCreateTime(user.getCreateTime() == null ? null : user.getCreateTime().format(DT));
        return vo;
    }
}
