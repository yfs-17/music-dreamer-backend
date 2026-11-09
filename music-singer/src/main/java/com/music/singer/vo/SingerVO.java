package com.music.singer.vo;

import com.music.singer.entity.Singer;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 对外返回的歌手信息，字段与前端 types/singer.ts 的 Singer 对齐。
 */
@Data
public class SingerVO implements Serializable {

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

    public static SingerVO from(Singer singer) {
        if (singer == null) {
            return null;
        }
        SingerVO vo = new SingerVO();
        vo.setId(singer.getId());
        vo.setUserId(singer.getUserId());
        vo.setSingerName(singer.getSingerName());
        vo.setAvatarUrl(singer.getAvatarUrl());
        vo.setIntro(singer.getIntro());
        vo.setRegion(singer.getRegion());
        vo.setFollowCount(singer.getFollowCount());
        vo.setSongCount(singer.getSongCount());
        vo.setStatus(singer.getStatus());
        vo.setCreateTime(singer.getCreateTime());
        vo.setUpdateTime(singer.getUpdateTime());
        return vo;
    }
}
