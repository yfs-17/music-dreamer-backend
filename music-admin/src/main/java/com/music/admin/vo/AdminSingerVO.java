package com.music.admin.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/** music-singer /internal/singer 返回结构的镜像 */
@Data
public class AdminSingerVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;
    private String singerName;
    private String avatarUrl;
    private String intro;
    private String region;
    private Integer followCount;
    private Integer songCount;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
