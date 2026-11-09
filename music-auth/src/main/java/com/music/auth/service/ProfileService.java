package com.music.auth.service;

import com.music.auth.dto.UpdateProfileDTO;
import com.music.auth.vo.UserInfoVO;

/**
 * 个人资料维护。与 {@link AuthService} 分开：那边管的是「你是谁」（登录、注册、登出），
 * 这边管的是「你长什么样」。
 */
public interface ProfileService {

    /** 局部更新个人资料，只改请求里出现过的字段，返回更新后的完整信息 */
    UserInfoVO updateProfile(Long userId, UpdateProfileDTO dto);
}
