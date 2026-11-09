package com.music.music.vo;

import com.music.music.entity.Download;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/** 对外返回的下载记录 */
@Data
public class DownloadVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long songId;
    private String songName;
    private String singerName;
    private String coverUrl;
    private String audioUrl;
    private Integer duration;
    private LocalDateTime createTime;

    public static DownloadVO from(Download download) {
        if (download == null) {
            return null;
        }
        DownloadVO vo = new DownloadVO();
        vo.setId(download.getId());
        vo.setSongId(download.getSongId());
        vo.setSongName(download.getSongName());
        vo.setSingerName(download.getSingerName());
        vo.setCoverUrl(download.getCoverUrl());
        vo.setAudioUrl(download.getAudioUrl());
        vo.setDuration(download.getDuration());
        vo.setCreateTime(download.getCreateTime());
        return vo;
    }
}
