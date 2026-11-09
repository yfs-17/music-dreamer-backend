package com.music.music.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 管理端发布 / 编辑歌曲。
 * playCount / likeCount / commentCount 由系统维护，不接受前端设置。
 */
@Data
public class SongSaveDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "歌曲名不能为空")
    @Size(max = 150, message = "歌曲名最长 150 个字符")
    private String songName;

    @NotNull(message = "歌手ID不能为空")
    private Long singerId;

    @Size(max = 100, message = "歌手名最长 100 个字符")
    private String singerName;

    private Long albumId;

    @Size(max = 150, message = "专辑名最长 150 个字符")
    private String albumName;

    @Size(max = 255, message = "封面地址最长 255 个字符")
    private String coverUrl;

    @NotBlank(message = "音频地址不能为空")
    @Size(max = 255, message = "音频地址最长 255 个字符")
    private String audioUrl;

    @Size(max = 255, message = "歌词地址最长 255 个字符")
    private String lyricUrl;

    private String lyricText;

    @Min(value = 0, message = "时长不能为负数")
    private Integer duration;

    @Size(max = 255, message = "标签最长 255 个字符")
    private String tags;

    /** 1 上架 0 下架，不传默认上架 */
    @Min(value = 0, message = "状态取值不正确")
    @Max(value = 1, message = "状态取值不正确")
    private Integer status;
}
