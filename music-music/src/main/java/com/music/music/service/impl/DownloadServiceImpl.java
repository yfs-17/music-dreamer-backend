package com.music.music.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.music.dto.DownloadCreateDTO;
import com.music.music.entity.Download;
import com.music.music.entity.Song;
import com.music.music.mapper.DownloadMapper;
import com.music.music.mapper.SongMapper;
import com.music.music.service.DownloadService;
import com.music.music.vo.DownloadVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class DownloadServiceImpl implements DownloadService {

    private static final int STATUS_ENABLED = 1;

    private final DownloadMapper downloadMapper;
    private final SongMapper songMapper;

    @Override
    public PageResult<DownloadVO> page(Long userId, PageQuery query) {
        Page<Download> page = downloadMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()),
                Wrappers.<Download>lambdaQuery()
                        .eq(Download::getUserId, userId)
                        .orderByDesc(Download::getCreateTime)
                        .orderByDesc(Download::getId));
        return PageResult.of(page, DownloadVO::from);
    }

    @Override
    public DownloadVO record(Long userId, DownloadCreateDTO dto) {
        Song song = songMapper.selectById(dto.getSongId());
        if (song == null || !Integer.valueOf(STATUS_ENABLED).equals(song.getStatus())) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "歌曲不存在或已下架");
        }

        Download existing = downloadMapper.selectOne(Wrappers.<Download>lambdaQuery()
                .eq(Download::getUserId, userId)
                .eq(Download::getSongId, song.getId())
                .last("limit 1"));
        if (existing != null) {
            // 重复下载把记录置顶，不产生重复行
            downloadMapper.update(null, Wrappers.<Download>lambdaUpdate()
                    .eq(Download::getId, existing.getId())
                    .set(Download::getCreateTime, LocalDateTime.now()));
            return DownloadVO.from(downloadMapper.selectById(existing.getId()));
        }

        // 歌名/歌手/封面按 songId 从库里回填，不信任前端传值
        Download download = new Download();
        download.setUserId(userId);
        download.setSongId(song.getId());
        download.setSongName(song.getSongName());
        download.setSingerName(song.getSingerName());
        download.setCoverUrl(song.getCoverUrl());
        download.setAudioUrl(song.getAudioUrl());
        download.setDuration(song.getDuration());
        try {
            downloadMapper.insert(download);
        } catch (DuplicateKeyException e) {
            // 并发重复点击：唯一索引 uk_user_song 兜底，返回已有记录
            log.warn("并发下载记录撞唯一索引: userId={}, songId={}", userId, song.getId());
            Download record = downloadMapper.selectOne(Wrappers.<Download>lambdaQuery()
                    .eq(Download::getUserId, userId)
                    .eq(Download::getSongId, song.getId())
                    .last("limit 1"));
            return DownloadVO.from(record);
        }
        return DownloadVO.from(downloadMapper.selectById(download.getId()));
    }

    @Override
    public void remove(Long userId, Long songId) {
        downloadMapper.delete(Wrappers.<Download>lambdaQuery()
                .eq(Download::getUserId, userId)
                .eq(Download::getSongId, songId));
    }

    @Override
    public void clear(Long userId) {
        downloadMapper.delete(Wrappers.<Download>lambdaQuery()
                .eq(Download::getUserId, userId));
    }
}
