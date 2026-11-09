package com.music.list.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 向歌单添加歌曲。
 * 歌曲名 / 歌手 / 封面 / 音频地址由前端从歌曲数据带过来，冗余存入 t_playlist_song，
 * 这样播放歌单时不需要再跨服务查询。
 */
@Data
public class PlaylistSongAddDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "歌曲ID不能为空")
    private Long songId;

    @Size(max = 150, message = "歌曲名最长 150 个字符")
    private String songName;

    @Size(max = 100, message = "歌手名最长 100 个字符")
    private String singerName;

    @Size(max = 255, message = "封面地址最长 255 个字符")
    private String coverUrl;

    @Size(max = 255, message = "音频地址最长 255 个字符")
    private String audioUrl;

    @Min(value = 0, message = "时长不能为负数")
    private Integer duration;
}
