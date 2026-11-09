package com.music.music.vo;

import com.music.music.entity.Song;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 对外返回的歌曲信息，字段与前端 types/music.ts 的 Song 对齐。
 * 不含 isDeleted 这类内部字段。
 */
@Data
public class SongVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String songName;
    private Long singerId;
    private String singerName;
    private Long albumId;
    private String albumName;
    private String coverUrl;
    private String audioUrl;
    private String lyricUrl;
    private String lyricText;
    private Integer duration;
    private String tags;
    private Integer playCount;
    private Integer likeCount;
    private Integer commentCount;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public static SongVO from(Song song) {
        if (song == null) {
            return null;
        }
        SongVO vo = new SongVO();
        vo.setId(song.getId());
        vo.setSongName(song.getSongName());
        vo.setSingerId(song.getSingerId());
        vo.setSingerName(song.getSingerName());
        vo.setAlbumId(song.getAlbumId());
        vo.setAlbumName(song.getAlbumName());
        vo.setCoverUrl(song.getCoverUrl());
        vo.setAudioUrl(song.getAudioUrl());
        vo.setLyricUrl(song.getLyricUrl());
        vo.setLyricText(song.getLyricText());
        vo.setDuration(song.getDuration());
        vo.setTags(song.getTags());
        vo.setPlayCount(song.getPlayCount());
        vo.setLikeCount(song.getLikeCount());
        vo.setCommentCount(song.getCommentCount());
        vo.setStatus(song.getStatus());
        vo.setCreateTime(song.getCreateTime());
        vo.setUpdateTime(song.getUpdateTime());
        return vo;
    }
}
