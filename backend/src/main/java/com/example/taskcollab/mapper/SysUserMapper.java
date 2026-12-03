package com.example.taskcollab.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.taskcollab.domain.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户数据访问层。简单 CRUD 复用 BaseMapper，此处仅定义登录/唯一性校验所需的查询。
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 按用户名查询（登录校验用）。逻辑删除的记录自动被 MyBatis-Plus 过滤，
     * 但此处为原生 SQL，需显式加 deleted = 0。
     */
    @Select("SELECT * FROM sys_user WHERE username = #{username} AND deleted = 0 LIMIT 1")
    SysUser selectByUsername(@Param("username") String username);
}
