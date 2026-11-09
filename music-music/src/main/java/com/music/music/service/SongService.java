package com.music.music.service;

import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.music.vo.SongVO;

import java.util.List;

public interface SongService {

    /** 分页查询上架歌曲，支持按歌名 / 歌手 / 专辑模糊搜索 */
    default PageResult<SongVO> page(PageQuery query) {
        return page(query, null, null);
    }

    /** 分页查询，并可精确按歌手 / 专辑过滤（歌手详情、专辑详情用） */
    PageResult<SongVO> page(PageQuery query, Long singerId, Long albumId);

    /** 搜索歌曲。关键字为空时返回空页，不退化成查全库 */
    PageResult<SongVO> search(PageQuery query);

    /** 歌曲详情，下架或不存在时抛 NOT_FOUND */
    SongVO detail(Long id);

    /**
     * 按 ID 批量查询上架歌曲，用于「我喜欢音乐 / 我的收藏」一次性取齐播放所需字段。
     * 不保证返回顺序，调用方如需保持收藏顺序请自行重排。
     */
    List<SongVO> listByIds(List<Long> ids);

    /** 热门歌曲，按播放量倒序 */
    List<SongVO> hot(int limit);

    /** 每日推荐，当前为随机推荐 */
    List<SongVO> recommend(int limit);

    /**
     * 榜单：hot 按播放量、new 按上架时间、like 按收藏数。
     * 未知 type 退回 hot。
     */
    List<SongVO> rank(String type, int limit);
}
