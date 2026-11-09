package com.music.music.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.music.dto.AlbumSaveDTO;
import com.music.music.entity.Album;
import com.music.music.entity.Song;
import com.music.music.mapper.AlbumMapper;
import com.music.music.mapper.SongMapper;
import com.music.music.service.AdminAlbumService;
import com.music.music.service.AlbumService;
import com.music.music.vo.AlbumVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminAlbumServiceImpl implements AdminAlbumService {

    private final AlbumMapper albumMapper;
    private final SongMapper songMapper;
    private final AlbumService albumService;

    @Override
    public PageResult<AlbumVO> page(PageQuery query) {
        // 复用前台分页：已包含关键字搜索（专辑名 / 歌手名）与逻辑删除过滤
        return albumService.page(query, null);
    }

    @Override
    public List<AlbumVO> options() {
        return albumMapper.selectList(Wrappers.<Album>lambdaQuery()
                        .orderByAsc(Album::getAlbumName)
                        .orderByAsc(Album::getId))
                .stream()
                .map(AlbumVO::from)
                .toList();
    }

    @Override
    public AlbumVO create(AlbumSaveDTO dto) {
        Album album = new Album();
        album.setAlbumName(StrUtil.trim(dto.getAlbumName()));
        album.setSingerId(dto.getSingerId());
        album.setSingerName(StrUtil.trimToNull(dto.getSingerName()));
        album.setCoverUrl(StrUtil.trimToNull(dto.getCoverUrl()));
        album.setIntro(StrUtil.trimToNull(dto.getIntro()));
        album.setReleaseDate(dto.getReleaseDate());
        albumMapper.insert(album);
        return AlbumVO.from(albumMapper.selectById(album.getId()));
    }

    @Override
    public AlbumVO update(Long id, AlbumSaveDTO dto) {
        requireAlbum(id);
        // UpdateWrapper 允许把这些字段清空（updateById 会跳过 null）
        albumMapper.update(null, Wrappers.<Album>lambdaUpdate()
                .eq(Album::getId, id)
                .set(Album::getAlbumName, StrUtil.trim(dto.getAlbumName()))
                .set(Album::getSingerId, dto.getSingerId())
                .set(Album::getSingerName, StrUtil.trimToNull(dto.getSingerName()))
                .set(Album::getCoverUrl, StrUtil.trimToNull(dto.getCoverUrl()))
                .set(Album::getIntro, StrUtil.trimToNull(dto.getIntro()))
                .set(Album::getReleaseDate, dto.getReleaseDate()));
        return AlbumVO.from(albumMapper.selectById(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        requireAlbum(id);
        // 先解除歌曲归属，避免歌曲指向一个已删除的专辑
        songMapper.update(null, Wrappers.<Song>lambdaUpdate()
                .eq(Song::getAlbumId, id)
                .set(Song::getAlbumId, null)
                .set(Song::getAlbumName, null));
        albumMapper.deleteById(id);
    }

    private Album requireAlbum(Long id) {
        Album album = albumMapper.selectById(id);
        if (album == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "专辑不存在");
        }
        return album;
    }
}
