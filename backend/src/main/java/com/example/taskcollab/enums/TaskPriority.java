package com.example.taskcollab.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.example.taskcollab.common.BusinessException;
import com.example.taskcollab.common.ErrorCode;
import lombok.Getter;

/**
 * 任务优先级：1-高 2-中 3-低。
 */
@Getter
public enum TaskPriority {

    HIGH(1, "高"),
    MEDIUM(2, "中"),
    LOW(3, "低");

    @EnumValue
    private final Integer code;
    private final String desc;

    TaskPriority(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /** 依据数据库存储的整型编码反查枚举，取值非法时抛出业务异常 */
    public static TaskPriority of(Integer code) {
        for (TaskPriority p : values()) {
            if (p.code.equals(code)) {
                return p;
            }
        }
        throw new BusinessException(ErrorCode.INVALID_PRIORITY);
    }
}
