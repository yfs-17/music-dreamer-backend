package com.music.like.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 收藏 / 取消收藏。
 * targetName、targetCover 是展示用冗余字段，由前端带入（拆库后 like 服务查不到歌曲/歌单库）。
 */
@Data
public class LikeToggleDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "收藏目标ID不能为空")
    private Long targetId;

    /** 1 歌曲 2 歌单 3 歌手 */
    @NotNull(message = "收藏类型不能为空")
    @Min(value = 1, message = "收藏类型取值不正确")
    @Max(value = 3, message = "收藏类型取值不正确")
    private Integer targetType;

    @Size(max = 150, message = "名称最长 150 个字符")
    private String targetName;

    @Size(max = 255, message = "封面地址最长 255 个字符")
    private String targetCover;
}
