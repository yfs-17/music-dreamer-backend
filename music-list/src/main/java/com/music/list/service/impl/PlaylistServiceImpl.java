package com.music.list.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.list.dto.PlaylistSaveDTO;
import com.music.list.dto.PlaylistSongAddDTO;
import com.music.list.entity.Playlist;
import com.music.list.entity.PlaylistSong;
import com.music.list.mapper.PlaylistMapper;
import com.music.list.mapper.PlaylistSongMapper;
import com.music.list.service.PlaylistService;
import com.music.list.vo.PlaylistDetailVO;
import com.music.list.vo.PlaylistSongVO;
import com.music.list.vo.PlaylistVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlaylistServiceImpl implements PlaylistService {

    private static final int PUBLIC = 1;
    private static final int MAX_LIMIT = 50;

    private final PlaylistMapper playlistMapper;
    private final PlaylistSongMapper playlistSongMapper;

    @Override
    public PageResult<PlaylistVO> page(PageQuery query) {
        String kw = StrUtil.trimToNull(query.getKeyword());
        Page<Playlist> page = playlistMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()),
                Wrappers.<Playlist>lambdaQuery()
                        .eq(Playlist::getIsPublic, PUBLIC)
                        .and(kw != null, w -> w
                                .like(Playlist::getTitle, kw)
                                .or().like(Playlist::getCreatorNickname, kw))
                        .orderByDesc(Playlist::getPlayCount)
                        .orderByDesc(Playlist::getId));
        return PageResult.of(page, PlaylistVO::from);
    }

    @Override
    public List<PlaylistVO> hot(int limit) {
        int size = Math.min(Math.max(limit, 1), MAX_LIMIT);
        return playlistMapper.selectList(Wrappers.<Playlist>lambdaQuery()
                        .eq(Playlist::getIsPublic, PUBLIC)
                        .orderByDesc(Playlist::getPlayCount)
                        .orderByDesc(Playlist::getId)
                        .last("limit " + size))
                .stream()
                .map(PlaylistVO::from)
                .toList();
    }

    @Override
    public PageResult<PlaylistVO> mine(Long userId, PageQuery query) {
        Page<Playlist> page = playlistMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()),
                Wrappers.<Playlist>lambdaQuery()
                        .eq(Playlist::getUserId, userId)
                        .orderByDesc(Playlist::getCreateTime)
                        .orderByDesc(Playlist::getId));
        return PageResult.of(page, PlaylistVO::from);
    }

    @Override
    public PlaylistDetailVO detail(Long id, Long userId) {
        Playlist playlist = playlistMapper.selectById(id);
        if (playlist == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "歌单不存在");
        }
        // 私密歌单只有创建者能看；未登录时 userId 为 null，自然被挡在外面
        if (!Integer.valueOf(PUBLIC).equals(playlist.getIsPublic())
                && !playlist.getUserId().equals(userId)) {
            throw new BizException(ResultCode.FORBIDDEN.getCode(), "该歌单为私密歌单");
        }

        PlaylistDetailVO detail = new PlaylistDetailVO();
        detail.setPlaylist(PlaylistVO.from(playlist));
        detail.setSongs(playlistSongMapper.selectList(Wrappers.<PlaylistSong>lambdaQuery()
                        .eq(PlaylistSong::getPlaylistId, id)
                        .orderByAsc(PlaylistSong::getSort)
                        .orderByAsc(PlaylistSong::getId))
                .stream()
                .map(PlaylistSongVO::from)
                .toList());
        return detail;
    }

    @Override
    public PlaylistVO create(Long userId, PlaylistSaveDTO dto) {
        Playlist playlist = new Playlist();
        playlist.setUserId(userId);
        playlist.setCreatorNickname(StrUtil.trimToNull(dto.getCreatorNickname()));
        playlist.setTitle(StrUtil.trim(dto.getTitle()));
        playlist.setCoverUrl(StrUtil.trimToNull(dto.getCoverUrl()));
        playlist.setDescription(StrUtil.trimToNull(dto.getDescription()));
        playlist.setSongCount(0);
        playlist.setPlayCount(0);
        playlist.setLikeCount(0);
        playlist.setIsPublic(dto.getIsPublic() == null ? PUBLIC : dto.getIsPublic());
        playlistMapper.insert(playlist);
        // create_time / update_time 由数据库默认值填充，重新查一次再返回
        return PlaylistVO.from(playlistMapper.selectById(playlist.getId()));
    }

    @Override
    public PlaylistVO update(Long userId, Long id, PlaylistSaveDTO dto) {
        requireOwned(id, userId);

        // 用 UpdateWrapper：描述、封面传空串要能真的清空，
        // updateById 的 NOT_NULL 策略会把 null 整个跳过。
        playlistMapper.update(null, Wrappers.<Playlist>lambdaUpdate()
                .eq(Playlist::getId, id)
                .set(Playlist::getTitle, StrUtil.trim(dto.getTitle()))
                .set(Playlist::getCoverUrl, StrUtil.trimToNull(dto.getCoverUrl()))
                .set(Playlist::getDescription, StrUtil.trimToNull(dto.getDescription()))
                .set(Playlist::getCreatorNickname, StrUtil.trimToNull(dto.getCreatorNickname()))
                .set(dto.getIsPublic() != null, Playlist::getIsPublic,
                        dto.getIsPublic() == null ? PUBLIC : dto.getIsPublic()));

        return PlaylistVO.from(playlistMapper.selectById(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId, Long id) {
        requireOwned(id, userId);
        playlistMapper.deleteById(id);
        // t_playlist_song 没有逻辑删除列，删歌单时直接清掉关联
        playlistSongMapper.delete(Wrappers.<PlaylistSong>lambdaQuery()
                .eq(PlaylistSong::getPlaylistId, id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PlaylistSongVO addSong(Long userId, Long playlistId, PlaylistSongAddDTO dto) {
        Playlist playlist = requireOwned(playlistId, userId);

        long existed = playlistSongMapper.selectCount(Wrappers.<PlaylistSong>lambdaQuery()
                .eq(PlaylistSong::getPlaylistId, playlistId)
                .eq(PlaylistSong::getSongId, dto.getSongId()));
        if (existed > 0) {
            throw new BizException("该歌曲已在歌单中");
        }

        PlaylistSong song = new PlaylistSong();
        song.setPlaylistId(playlistId);
        song.setSongId(dto.getSongId());
        song.setSongName(dto.getSongName());
        song.setSingerName(dto.getSingerName());
        song.setCoverUrl(dto.getCoverUrl());
        song.setAudioUrl(dto.getAudioUrl());
        song.setDuration(dto.getDuration() == null ? 0 : dto.getDuration());
        song.setSort(playlist.getSongCount() == null ? 0 : playlist.getSongCount() + 1);
        playlistSongMapper.insert(song);

        playlistMapper.update(null, Wrappers.<Playlist>lambdaUpdate()
                .eq(Playlist::getId, playlistId)
                .setSql("song_count = song_count + 1"));

        return PlaylistSongVO.from(song);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeSong(Long userId, Long playlistId, Long songId) {
        requireOwned(playlistId, userId);

        int removed = playlistSongMapper.delete(Wrappers.<PlaylistSong>lambdaQuery()
                .eq(PlaylistSong::getPlaylistId, playlistId)
                .eq(PlaylistSong::getSongId, songId));
        if (removed > 0) {
            // GREATEST 防止并发下减成负数
            playlistMapper.update(null, Wrappers.<Playlist>lambdaUpdate()
                    .eq(Playlist::getId, playlistId)
                    .setSql("song_count = GREATEST(song_count - 1, 0)"));
        }
    }

    /** 校验歌单存在且属于当前用户，返回歌单当前状态 */
    private Playlist requireOwned(Long id, Long userId) {
        Playlist playlist = playlistMapper.selectById(id);
        if (playlist == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "歌单不存在");
        }
        if (!playlist.getUserId().equals(userId)) {
            throw new BizException(ResultCode.FORBIDDEN.getCode(), "只能操作自己创建的歌单");
        }
        return playlist;
    }
}
