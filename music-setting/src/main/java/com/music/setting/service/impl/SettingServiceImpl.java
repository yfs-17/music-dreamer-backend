package com.music.setting.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.music.setting.dto.SettingSaveDTO;
import com.music.setting.entity.UserSetting;
import com.music.setting.mapper.UserSettingMapper;
import com.music.setting.service.SettingService;
import com.music.setting.vo.UserSettingVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class SettingServiceImpl implements SettingService {

    private static final int DEFAULT_PLAY_MODE = 0;
    private static final int DEFAULT_VOLUME = 50;
    private static final int DEFAULT_LYRIC_FONT_SIZE = 14;
    private static final String DEFAULT_THEME = "light";

    private final UserSettingMapper userSettingMapper;

    @Override
    public UserSettingVO get(Long userId) {
        UserSetting setting = find(userId);
        return setting == null ? UserSettingVO.defaults(userId) : UserSettingVO.from(setting);
    }

    @Override
    public UserSettingVO save(Long userId, SettingSaveDTO dto) {
        UserSetting existing = find(userId);
        if (existing == null) {
            // 首次保存：没传的项落默认值
            UserSetting setting = new UserSetting();
            setting.setUserId(userId);
            setting.setPlayMode(dto.getPlayMode() == null ? DEFAULT_PLAY_MODE : dto.getPlayMode());
            setting.setVolume(dto.getVolume() == null ? DEFAULT_VOLUME : dto.getVolume());
            setting.setLyricFontSize(
                    dto.getLyricFontSize() == null ? DEFAULT_LYRIC_FONT_SIZE : dto.getLyricFontSize());
            setting.setTheme(dto.getTheme() == null ? DEFAULT_THEME : dto.getTheme());
            try {
                userSettingMapper.insert(setting);
            } catch (DuplicateKeyException e) {
                // 同一用户并发首次保存：唯一索引挡住第二条，退回更新路径
                log.warn("并发创建设置撞唯一索引，转为更新: userId={}", userId);
                update(userId, dto);
            }
            return get(userId);
        }

        update(userId, dto);
        return get(userId);
    }

    private void update(Long userId, SettingSaveDTO dto) {
        userSettingMapper.update(null, Wrappers.<UserSetting>lambdaUpdate()
                .eq(UserSetting::getUserId, userId)
                .set(dto.getPlayMode() != null, UserSetting::getPlayMode, dto.getPlayMode())
                .set(dto.getVolume() != null, UserSetting::getVolume, dto.getVolume())
                .set(dto.getLyricFontSize() != null,
                        UserSetting::getLyricFontSize, dto.getLyricFontSize())
                .set(dto.getTheme() != null, UserSetting::getTheme, dto.getTheme()));
    }

    private UserSetting find(Long userId) {
        return userSettingMapper.selectOne(Wrappers.<UserSetting>lambdaQuery()
                .eq(UserSetting::getUserId, userId)
                .last("limit 1"));
    }
}
