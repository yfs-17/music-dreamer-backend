package com.music.admin.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/** music-list /internal/playlist 返回结构的镜像 */
@Data
public class AdminPlaylistVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;
    private String creatorNickname;
    private String title;
    private String coverUrl;
    private String description;
    private Integer songCount;
    private Integer playCount;
    private Integer likeCount;
    private Integer isPublic;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
