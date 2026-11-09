package com.music.auth.service;

import com.music.auth.dto.LoginDTO;
import com.music.auth.dto.RegisterDTO;
import com.music.auth.dto.UpdatePasswordDTO;
import com.music.auth.vo.LoginVO;
import com.music.auth.vo.UserInfoVO;

public interface AuthService {

    /** 账号密码登录，签发 token */
    LoginVO login(LoginDTO dto);

    /** 注册成功后直接签发 token，省掉前端再登录一次 */
    LoginVO register(RegisterDTO dto);

    /** 把 token 写入 Redis 黑名单，网关据此立即拒绝该 token */
    void logout(String token);

    /** 按网关透传的 userId 查当前用户 */
    UserInfoVO currentUser(Long userId);

    /**
     * 校验原密码后改写密码，并把当前 token 打进黑名单 —— 客户端必须清掉本地登录态跳登录页。
     * token 必须传原始 token：要失效的是「正在用的这个凭证」，光有 userId 定位不到。
     */
    void changePassword(Long userId, String token, UpdatePasswordDTO dto);
}
