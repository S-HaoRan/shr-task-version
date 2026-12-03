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
    private long pages;

    public PageResult(List<T> records, long total, long page, long size) {
        this.records = records;
        this.total = total;
        this.page = page;
        this.size = size;
        this.pages = size <= 0 ? 0 : (total + size - 1) / size;
    }
}
