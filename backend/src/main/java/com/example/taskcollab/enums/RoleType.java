package com.example.taskcollab.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

/**
 * 用户角色。数据库以字符串存储 role 字段。
 */
@Getter
public enum RoleType {

    USER("USER", "普通用户"),
    ADMIN("ADMIN", "管理员");

    @EnumValue // MyBatis-Plus 存取时使用该字段
    private final String code;
    private final String desc;

    RoleType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
