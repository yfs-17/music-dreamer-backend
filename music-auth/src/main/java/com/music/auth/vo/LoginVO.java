package com.music.auth.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class LoginVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String token;

    /** 固定 Bearer，前端拼 Authorization 头时用 */
    private String tokenType;

    /** 有效期（秒），前端可据此提前续期 */
    private Long expiresIn;

    private UserInfoVO userInfo;

    public static LoginVO of(String token, long expiresIn, UserInfoVO userInfo) {
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setTokenType("Bearer");
        vo.setExpiresIn(expiresIn);
        vo.setUserInfo(userInfo);
        return vo;
    }
}
