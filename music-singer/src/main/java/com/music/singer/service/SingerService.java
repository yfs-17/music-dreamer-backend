package com.music.singer.service;

import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.singer.vo.SingerVO;

import java.util.List;

public interface SingerService {

    /** 分页查询上架歌手，支持按歌手名 / 地区模糊搜索 */
    PageResult<SingerVO> page(PageQuery query);

    /** 热门歌手，按关注数倒序 */
    List<SingerVO> hot(int limit);

    /** 歌手详情，下架或不存在时抛 NOT_FOUND */
    SingerVO detail(Long id);
}
