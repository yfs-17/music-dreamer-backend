package com.music.setting.service;

import com.music.setting.dto.SettingSaveDTO;
import com.music.setting.vo.UserSettingVO;

public interface SettingService {

    /** 当前用户设置。没有记录时返回默认值（不落库） */
    UserSettingVO get(Long userId);

    /** 局部更新，没有记录时先创建；返回更新后的完整设置 */
    UserSettingVO save(Long userId, SettingSaveDTO dto);
}
