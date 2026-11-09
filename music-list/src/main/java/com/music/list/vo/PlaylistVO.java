package com.music.list.vo;

import com.music.list.entity.Playlist;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 对外返回的歌单信息，字段与前端 types/music.ts 的 Playlist 对齐。
 */
@Data
public class PlaylistVO implements Serializable {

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

    public static PlaylistVO from(Playlist playlist) {
        if (playlist == null) {
            return null;
        }
        PlaylistVO vo = new PlaylistVO();
        vo.setId(playlist.getId());
        vo.setUserId(playlist.getUserId());
        vo.setCreatorNickname(playlist.getCreatorNickname());
        vo.setTitle(playlist.getTitle());
        vo.setCoverUrl(playlist.getCoverUrl());
        vo.setDescription(playlist.getDescription());
        vo.setSongCount(playlist.getSongCount());
        vo.setPlayCount(playlist.getPlayCount());
        vo.setLikeCount(playlist.getLikeCount());
        vo.setIsPublic(playlist.getIsPublic());
        vo.setCreateTime(playlist.getCreateTime());
        vo.setUpdateTime(playlist.getUpdateTime());
        return vo;
    }
}
