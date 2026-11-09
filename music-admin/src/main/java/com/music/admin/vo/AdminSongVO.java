package com.music.admin.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/** music-music /internal/song 返回结构的镜像 */
@Data
public class AdminSongVO implements Serializable {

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
}
