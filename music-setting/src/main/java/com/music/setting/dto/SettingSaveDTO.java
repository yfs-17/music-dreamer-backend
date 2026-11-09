package com.music.setting.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 局部更新用户设置：字段为 null 表示本次不改。
 * 不能用 @NotNull —— 前端通常只提交变化的那一项。
 */
@Data
public class SettingSaveDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 0 顺序 1 单曲 2 随机 */
    @Min(value = 0, message = "播放模式取值不正确")
    @Max(value = 2, message = "播放模式取值不正确")
    private Integer playMode;

    @Min(value = 0, message = "音量取值不正确")
    @Max(value = 100, message = "音量取值不正确")
    private Integer volume;

    @Min(value = 12, message = "歌词字号取值不正确")
    @Max(value = 28, message = "歌词字号取值不正确")
    private Integer lyricFontSize;

    @Size(max = 20, message = "主题名最长 20 个字符")
    private String theme;
}
