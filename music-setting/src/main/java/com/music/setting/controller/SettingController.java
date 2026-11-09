package com.music.setting.controller;

import com.music.common.constants.CommonConstants;
import com.music.common.core.R;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.setting.dto.SettingSaveDTO;
import com.music.setting.service.SettingService;
import com.music.setting.vo.UserSettingVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户播放设置，要求登录。
 */
@RestController
@RequestMapping("/setting")
@RequiredArgsConstructor
public class SettingController {

    private final SettingService settingService;

    @GetMapping("/me")
    public R<UserSettingVO> get(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId) {
        return R.ok(settingService.get(requireUserId(userId)));
    }

    @PutMapping("/me")
    public R<UserSettingVO> save(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @Valid @RequestBody SettingSaveDTO dto) {
        return R.ok("保存成功", settingService.save(requireUserId(userId), dto));
    }

    private Long requireUserId(Long userId) {
        if (userId == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        return userId;
    }
}
