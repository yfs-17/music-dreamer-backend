package com.music.list.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 歌单详情：歌单本身 + 歌曲列表。
 * 歌曲信息是冗余存储在 t_playlist_song 里的，不需要再跨服务查询。
 */
@Data
public class PlaylistDetailVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private PlaylistVO playlist;

    private List<PlaylistSongVO> songs;
}
