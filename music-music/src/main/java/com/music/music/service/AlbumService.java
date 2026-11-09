package com.music.music.service;

import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.music.vo.AlbumVO;

public interface AlbumService {

    /** 分页查询专辑，支持按专辑名 / 歌手名模糊搜索 */
    default PageResult<AlbumVO> page(PageQuery query) {
        return page(query, null);
    }

    /** 分页查询，并可精确按歌手过滤（歌手详情页展示专辑） */
    PageResult<AlbumVO> page(PageQuery query, Long singerId);

    /** 专辑详情，不存在时抛 NOT_FOUND */
    AlbumVO detail(Long id);
}
