package com.music.music.vo;

import com.music.music.entity.Album;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 对外返回的专辑信息，字段与前端 types/music.ts 的 Album 对齐。
 */
@Data
public class AlbumVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String albumName;
    private Long singerId;
    private String singerName;
    private String coverUrl;
    private String intro;
    private LocalDate releaseDate;
    private LocalDateTime createTime;

    public static AlbumVO from(Album album) {
        if (album == null) {
            return null;
        }
        AlbumVO vo = new AlbumVO();
        vo.setId(album.getId());
        vo.setAlbumName(album.getAlbumName());
        vo.setSingerId(album.getSingerId());
        vo.setSingerName(album.getSingerName());
        vo.setCoverUrl(album.getCoverUrl());
        vo.setIntro(album.getIntro());
        vo.setReleaseDate(album.getReleaseDate());
        vo.setCreateTime(album.getCreateTime());
        return vo;
    }
}
