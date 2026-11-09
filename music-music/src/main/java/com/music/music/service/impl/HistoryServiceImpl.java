package com.music.music.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.music.dto.PlayRecordDTO;
import com.music.music.entity.History;
import com.music.music.entity.Song;
import com.music.music.mapper.HistoryMapper;
import com.music.music.mapper.SongMapper;
import com.music.music.service.HistoryService;
import com.music.music.vo.HistoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class HistoryServiceImpl implements HistoryService {

    private static final int STATUS_ENABLED = 1;
    private static final int MAX_PLAY_DURATION = 86400;

    private final HistoryMapper historyMapper;
    private final SongMapper songMapper;

    @Override
    public PageResult<HistoryVO> page(Long userId, PageQuery query) {
        Page<History> page = historyMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()),
                Wrappers.<History>lambdaQuery()
                        .eq(History::getUserId, userId)
                        .orderByDesc(History::getPlayTime)
                        .orderByDesc(History::getId));
        return PageResult.of(page, HistoryVO::from);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void record(Long userId, PlayRecordDTO dto) {
        Song song = songMapper.selectById(dto.getSongId());
        if (song == null || !Integer.valueOf(STATUS_ENABLED).equals(song.getStatus())) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "歌曲不存在或已下架");
        }

        // 歌名/歌手/封面按 songId 从库里回填，不信任前端传值
        History history = new History();
        history.setUserId(userId);
        history.setSongId(song.getId());
        history.setSongName(song.getSongName());
        history.setSingerName(song.getSingerName());
        history.setCoverUrl(song.getCoverUrl());
        history.setPlayTime(LocalDateTime.now());
        history.setPlayDuration(dto.getPlayDuration() == null
                ? 0
                : Math.min(Math.max(dto.getPlayDuration(), 0), MAX_PLAY_DURATION));
        historyMapper.insert(history);

        // 播放量是热门排序的依据，用 SQL 自增避免“读-改-写”丢更新
        songMapper.update(null, Wrappers.<Song>lambdaUpdate()
                .eq(Song::getId, song.getId())
                .setSql("play_count = play_count + 1"));
    }
}
