package com.music.music.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.music.dto.SongSaveDTO;
import com.music.music.entity.Song;
import com.music.music.mapper.SongMapper;
import com.music.music.service.AdminSongService;
import com.music.music.vo.SongVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminSongServiceImpl implements AdminSongService {

    private static final int STATUS_ENABLED = 1;

    private final SongMapper songMapper;

    @Override
    public PageResult<SongVO> page(PageQuery query) {
        String kw = StrUtil.trimToNull(query.getKeyword());
        Page<Song> page = songMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()),
                Wrappers.<Song>lambdaQuery()
                        .and(kw != null, w -> w
                                .like(Song::getSongName, kw)
                                .or().like(Song::getSingerName, kw)
                                .or().like(Song::getAlbumName, kw))
                        .orderByDesc(Song::getId));
        return PageResult.of(page, SongVO::from);
    }

    @Override
    public SongVO create(SongSaveDTO dto) {
        Song song = new Song();
        apply(song, dto);
        song.setPlayCount(0);
        song.setLikeCount(0);
        song.setCommentCount(0);
        song.setStatus(dto.getStatus() == null ? STATUS_ENABLED : dto.getStatus());
        songMapper.insert(song);
        // create_time / update_time 由数据库默认值填充
        return SongVO.from(songMapper.selectById(song.getId()));
    }

    @Override
    public SongVO update(Long id, SongSaveDTO dto) {
        requireSong(id);
        // 用 UpdateWrapper：歌词、专辑等字段传空串要能清空，updateById 会跳过 null
        songMapper.update(null, Wrappers.<Song>lambdaUpdate()
                .eq(Song::getId, id)
                .set(Song::getSongName, StrUtil.trim(dto.getSongName()))
                .set(Song::getSingerId, dto.getSingerId())
                .set(Song::getSingerName, StrUtil.trimToNull(dto.getSingerName()))
                .set(Song::getAlbumId, dto.getAlbumId())
                .set(Song::getAlbumName, StrUtil.trimToNull(dto.getAlbumName()))
                .set(Song::getCoverUrl, StrUtil.trimToNull(dto.getCoverUrl()))
                .set(Song::getAudioUrl, StrUtil.trim(dto.getAudioUrl()))
                .set(Song::getLyricUrl, StrUtil.trimToNull(dto.getLyricUrl()))
                .set(Song::getLyricText, StrUtil.trimToNull(dto.getLyricText()))
                .set(Song::getDuration, dto.getDuration() == null ? 0 : dto.getDuration())
                .set(Song::getTags, StrUtil.trimToNull(dto.getTags()))
                .set(dto.getStatus() != null, Song::getStatus,
                        dto.getStatus() == null ? STATUS_ENABLED : dto.getStatus()));
        return SongVO.from(songMapper.selectById(id));
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "状态只能是 0 或 1");
        }
        requireSong(id);
        songMapper.update(null, Wrappers.<Song>lambdaUpdate()
                .eq(Song::getId, id)
                .set(Song::getStatus, status));
    }

    @Override
    public void delete(Long id) {
        requireSong(id);
        // @TableLogic：这里执行的是 UPDATE is_deleted = 1
        songMapper.deleteById(id);
    }

    private void apply(Song song, SongSaveDTO dto) {
        song.setSongName(StrUtil.trim(dto.getSongName()));
        song.setSingerId(dto.getSingerId());
        song.setSingerName(StrUtil.trimToNull(dto.getSingerName()));
        song.setAlbumId(dto.getAlbumId());
        song.setAlbumName(StrUtil.trimToNull(dto.getAlbumName()));
        song.setCoverUrl(StrUtil.trimToNull(dto.getCoverUrl()));
        song.setAudioUrl(StrUtil.trim(dto.getAudioUrl()));
        song.setLyricUrl(StrUtil.trimToNull(dto.getLyricUrl()));
        song.setLyricText(StrUtil.trimToNull(dto.getLyricText()));
        song.setDuration(dto.getDuration() == null ? 0 : dto.getDuration());
        song.setTags(StrUtil.trimToNull(dto.getTags()));
    }

    private Song requireSong(Long id) {
        Song song = songMapper.selectById(id);
        if (song == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "歌曲不存在");
        }
        return song;
    }
}
