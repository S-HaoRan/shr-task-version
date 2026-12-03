package com.example.taskcollab.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.example.taskcollab.common.BusinessException;
import com.example.taskcollab.common.ErrorCode;
import lombok.Getter;

/**
 * 任务状态：0-待处理 1-进行中 2-已完成。
 */
@Getter
public enum TaskStatus {

    PENDING(0, "待处理"),
    PROCESSING(1, "进行中"),
    DONE(2, "已完成");

    @EnumValue
    private final Integer code;
    private final String desc;

    TaskStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /** 依据数据库存储的整型编码反查枚举，取值非法时抛出业务异常 */
    public static TaskStatus of(Integer code) {
        for (TaskStatus s : values()) {
            if (s.code.equals(code)) {
                return s;
            }
        }
        throw new BusinessException(ErrorCode.INVALID_STATUS);
    }
}
