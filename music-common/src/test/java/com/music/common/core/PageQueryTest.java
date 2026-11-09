package com.music.common.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PageQueryTest {

    @Test
    void defaults_shouldBeFirstPageWithTenItems() {
        PageQuery query = new PageQuery();

        assertEquals(1, query.getPageNum());
        assertEquals(10, query.getPageSize());
    }

    @Test
    void pageSizeOverLimit_shouldBeClamped() {
        PageQuery query = new PageQuery();
        query.setPageSize(100000);

        // 不设上限时 pageSize=100000 可以一次拉走整张表
        assertEquals(100, query.getPageSize());
    }

    @Test
    void invalidPageNum_shouldFallBackToOne() {
        PageQuery query = new PageQuery();
        query.setPageNum(-5);
        assertEquals(1, query.getPageNum());

        query.setPageNum(null);
        assertEquals(1, query.getPageNum());
    }

    @Test
    void nullPageSize_shouldUseDefault() {
        PageQuery query = new PageQuery();
        query.setPageSize(null);

        assertEquals(10, query.getPageSize());
    }
}
