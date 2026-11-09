package com.music.list.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.list.entity.Playlist;
import com.music.list.entity.PlaylistSong;
import com.music.list.mapper.PlaylistMapper;
import com.music.list.mapper.PlaylistSongMapper;
import com.music.list.service.AdminPlaylistService;
import com.music.list.vo.PlaylistVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminPlaylistServiceImpl implements AdminPlaylistService {

    private final PlaylistMapper playlistMapper;
    private final PlaylistSongMapper playlistSongMapper;

    @Override
    public PageResult<PlaylistVO> page(PageQuery query) {
        String kw = StrUtil.trimToNull(query.getKeyword());
        Page<Playlist> page = playlistMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()),
                Wrappers.<Playlist>lambdaQuery()
                        .and(kw != null, w -> w
                                .like(Playlist::getTitle, kw)
                                .or().like(Playlist::getCreatorNickname, kw))
                        .orderByDesc(Playlist::getId));
        return PageResult.of(page, PlaylistVO::from);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Playlist playlist = playlistMapper.selectById(id);
        if (playlist == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "歌单不存在");
        }
        playlistMapper.deleteById(id);
        playlistSongMapper.delete(Wrappers.<PlaylistSong>lambdaQuery()
                .eq(PlaylistSong::getPlaylistId, id));
    }
}
