package com.example.taskcollab.common;

import lombok.Data;

import java.util.List;

/**
 * 统一分页结果。
 *
 * @param <T> 列表元素类型
 */
@Data
public class PageResult<T> {

    private List<T> records;
    private long total;
    private long page;
    private long size;
    /** 总页数，由构造方法根据 total 与 size 计算 */
    private long pages;

    /**
     * 构造分页结果，自动计算总页数。
     *
     * @param records 当前页数据
     * @param total   记录总数
     * @param page    当前页码（从 1 开始）
     * @param size    每页条数
     */
    public PageResult(List<T> records, long total, long page, long size) {
        this.records = records;
        this.total = total;
        this.page = page;
        this.size = size;
        // 向上取整计算总页数；size<=0 时置 0 防止除零
        this.pages = size <= 0 ? 0 : (total + size - 1) / size;
    }
}
