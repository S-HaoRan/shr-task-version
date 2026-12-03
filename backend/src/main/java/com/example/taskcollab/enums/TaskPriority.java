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

    public static TaskPriority of(Integer code) {
        for (TaskPriority p : values()) {
            if (p.code.equals(code)) {
                return p;
            }
        }
        throw new BusinessException(ErrorCode.INVALID_PRIORITY);
    }
}
