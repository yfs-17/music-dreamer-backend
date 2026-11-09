package com.music.setting.vo;

import com.music.setting.entity.UserSetting;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户播放设置。没有记录时由 service 返回一套默认值，前端不必处理 null。
 */
@Data
public class UserSettingVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long userId;
    /** 播放模式：0顺序 1单曲 2随机 */
    private Integer playMode;
    /** 音量 0-100 */
    private Integer volume;
    private Integer lyricFontSize;
    private String theme;
    private LocalDateTime updateTime;

    public static UserSettingVO defaults(Long userId) {
        UserSettingVO vo = new UserSettingVO();
        vo.setUserId(userId);
        vo.setPlayMode(0);
        vo.setVolume(50);
        vo.setLyricFontSize(14);
        vo.setTheme("light");
        return vo;
    }

    public static UserSettingVO from(UserSetting setting) {
        if (setting == null) {
            return null;
        }
        UserSettingVO vo = new UserSettingVO();
        vo.setUserId(setting.getUserId());
        vo.setPlayMode(setting.getPlayMode());
        vo.setVolume(setting.getVolume());
        vo.setLyricFontSize(setting.getLyricFontSize());
        vo.setTheme(setting.getTheme());
        vo.setUpdateTime(setting.getUpdateTime());
        return vo;
    }
}
