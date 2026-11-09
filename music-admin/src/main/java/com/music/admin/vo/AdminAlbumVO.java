package com.music.admin.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** music-music /internal/album 返回结构的镜像 */
@Data
public class AdminAlbumVO implements Serializable {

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
}
