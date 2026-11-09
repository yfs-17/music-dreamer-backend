package com.music.common.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.function.Function;

/**
 * 分页返回体，字段名是 MyBatis-Plus {@link IPage} 的 JSON 形态，
 * 与前端 types/common.ts 的 PageResult 一一对应。
 *
 * <p>实体分页结果不要直接返回给前端，用 {@link #of(IPage, Function)} 转成 VO，
 * 避免把 isDeleted 之类的内部字段暴露出去。
 */
@Data
public class PageResult<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private List<T> records;

    private long total;

    private long size;

    private long current;

    private long pages;

    public static <T> PageResult<T> of(IPage<T> page) {
        return of(page, Function.identity());
    }

    /**
     * @param <E>    实体类型
     * @param <T>    对外 VO 类型
     * @param mapper 实体转 VO
     */
    public static <E, T> PageResult<T> of(IPage<E> page, Function<? super E, ? extends T> mapper) {
        PageResult<T> result = new PageResult<>();
        result.setRecords(page.getRecords().stream().<T>map(mapper).toList());
        result.setTotal(page.getTotal());
        result.setSize(page.getSize());
        result.setCurrent(page.getCurrent());
        result.setPages(page.getPages());
        return result;
    }
}
