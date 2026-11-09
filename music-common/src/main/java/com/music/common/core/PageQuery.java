package com.music.common.core;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 通用分页查询入参，字段名与前端 types/common.ts 的 PageQuery 对齐。
 *
 * <p>setter 里做边界收敛，Controller 不必再逐个校验：
 * 页码最小 1，每页 1-100 条。上限很重要 —— 不加限制时
 * {@code pageSize=100000} 可以把整张表一次拉走。
 */
@Data
public class PageQuery implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private Integer pageNum = 1;

    private Integer pageSize = DEFAULT_PAGE_SIZE;

    /** 模糊搜索关键字，各业务自行决定匹配哪些列 */
    private String keyword;

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize == null
                ? DEFAULT_PAGE_SIZE
                : Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE);
    }
}
