package com.music.music.vo;

import com.music.music.entity.History;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 对外返回的收听历史，字段与前端 types/music.ts 的 PlayHistory 对齐。
 */
@Data
public class HistoryVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;
    private Long songId;
    private String songName;
    private String singerName;
    private String coverUrl;
    private LocalDateTime playTime;
    private Integer playDuration;

    public static HistoryVO from(History history) {
        if (history == null) {
            return null;
        }
        HistoryVO vo = new HistoryVO();
        vo.setId(history.getId());
        vo.setUserId(history.getUserId());
        vo.setSongId(history.getSongId());
        vo.setSongName(history.getSongName());
        vo.setSingerName(history.getSingerName());
        vo.setCoverUrl(history.getCoverUrl());
        vo.setPlayTime(history.getPlayTime());
        vo.setPlayDuration(history.getPlayDuration());
        return vo;
    }
}
