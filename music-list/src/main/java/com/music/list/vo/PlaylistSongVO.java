package com.music.list.vo;

import com.music.list.entity.PlaylistSong;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 歌单内的一首歌，字段与前端 types/music.ts 的 PlaylistSong 对齐。
 */
@Data
public class PlaylistSongVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long playlistId;
    private Long songId;
    private String songName;
    private String singerName;
    private String coverUrl;
    private String audioUrl;
    private Integer duration;
    private Integer sort;
    private LocalDateTime createTime;

    public static PlaylistSongVO from(PlaylistSong song) {
        if (song == null) {
            return null;
        }
        PlaylistSongVO vo = new PlaylistSongVO();
        vo.setId(song.getId());
        vo.setPlaylistId(song.getPlaylistId());
        vo.setSongId(song.getSongId());
        vo.setSongName(song.getSongName());
        vo.setSingerName(song.getSingerName());
        vo.setCoverUrl(song.getCoverUrl());
        vo.setAudioUrl(song.getAudioUrl());
        vo.setDuration(song.getDuration());
        vo.setSort(song.getSort());
        vo.setCreateTime(song.getCreateTime());
        return vo;
    }
}
