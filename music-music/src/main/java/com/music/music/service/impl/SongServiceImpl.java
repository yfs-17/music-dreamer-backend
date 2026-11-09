package com.music.music.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.music.entity.Song;
import com.music.music.mapper.SongMapper;
import com.music.music.service.SongService;
import com.music.music.vo.SongVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SongServiceImpl implements SongService {

    private static final int STATUS_ENABLED = 1;

    /** 推荐/热门一次最多返回多少条，防止 limit 参数被放大成全表查询 */
    private static final int MAX_LIMIT = 50;

    private final SongMapper songMapper;

    @Override
    public PageResult<SongVO> page(PageQuery query, Long singerId, Long albumId) {
        Page<Song> page = songMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()),
                baseWrapper(query.getKeyword(), singerId, albumId));
        return PageResult.of(page, SongVO::from);
    }

    @Override
    public PageResult<SongVO> search(PageQuery query) {
        if (StrUtil.isBlank(query.getKeyword())) {
            // 空关键字不能退化成查全库，返回空页由前端提示
            return PageResult.of(new Page<>(query.getPageNum(), query.getPageSize()));
        }
        return page(query);
    }

    @Override
    public SongVO detail(Long id) {
        Song song = songMapper.selectById(id);
        if (song == null || !Integer.valueOf(STATUS_ENABLED).equals(song.getStatus())) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "歌曲不存在或已下架");
        }
        return SongVO.from(song);
    }

    @Override
    public List<SongVO> listByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        // 上限与收藏列表的单页大小一致，避免一次传过多 ID
        List<Long> distinctIds = ids.stream()
                .filter(java.util.Objects::nonNull)
                .distinct()
                .limit(200)
                .toList();
        if (distinctIds.isEmpty()) {
            return List.of();
        }
        return songMapper.selectList(Wrappers.<Song>lambdaQuery()
                        .in(Song::getId, distinctIds)
                        .eq(Song::getStatus, STATUS_ENABLED)
                        .orderByDesc(Song::getPlayCount))
                .stream()
                .map(SongVO::from)
                .toList();
    }

    @Override
    public List<SongVO> hot(int limit) {
        return songMapper.selectList(Wrappers.<Song>lambdaQuery()
                        .eq(Song::getStatus, STATUS_ENABLED)
                        .orderByDesc(Song::getPlayCount)
                        .orderByDesc(Song::getId)
                        .last("limit " + normalizeLimit(limit)))
                .stream()
                .map(SongVO::from)
                .toList();
    }

    @Override
    public List<SongVO> recommend(int limit) {
        // 数据量小，直接 RAND()；查询里没有用户画像，随机是最诚实的选择
        return songMapper.selectList(Wrappers.<Song>lambdaQuery()
                        .eq(Song::getStatus, STATUS_ENABLED)
                        .last("order by rand() limit " + normalizeLimit(limit)))
                .stream()
                .map(SongVO::from)
                .toList();
    }

    @Override
    public List<SongVO> rank(String type, int limit) {
        LambdaQueryWrapper<Song> wrapper = Wrappers.<Song>lambdaQuery()
                .eq(Song::getStatus, STATUS_ENABLED);
        switch (type == null ? "hot" : type) {
            case "new" -> wrapper.orderByDesc(Song::getCreateTime).orderByDesc(Song::getId);
            case "like" -> wrapper.orderByDesc(Song::getLikeCount).orderByDesc(Song::getId);
            default -> wrapper.orderByDesc(Song::getPlayCount).orderByDesc(Song::getId);
        }
        wrapper.last("limit " + normalizeLimit(limit));
        return songMapper.selectList(wrapper).stream().map(SongVO::from).toList();
    }

    private LambdaQueryWrapper<Song> baseWrapper(String keyword, Long singerId, Long albumId) {
        String kw = StrUtil.trimToNull(keyword);
        return Wrappers.<Song>lambdaQuery()
                .eq(Song::getStatus, STATUS_ENABLED)
                .eq(singerId != null, Song::getSingerId, singerId)
                .eq(albumId != null, Song::getAlbumId, albumId)
                .and(kw != null, wrapper -> wrapper
                        .like(Song::getSongName, kw)
                        .or().like(Song::getSingerName, kw)
                        .or().like(Song::getAlbumName, kw))
                .orderByDesc(Song::getPlayCount)
                .orderByDesc(Song::getId);
    }

    private int normalizeLimit(int limit) {
        return Math.min(Math.max(limit, 1), MAX_LIMIT);
    }
}
