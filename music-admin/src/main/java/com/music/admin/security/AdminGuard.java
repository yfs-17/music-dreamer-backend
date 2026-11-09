package com.music.admin.security;

import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;

public final class AdminGuard {

    /** 与 t_user.role 一致：3 管理员 */
    public static final int ROLE_ADMIN = 3;

    private AdminGuard() {
    }

    /**
     * 管理员校验。role 来自网关写入的 X-User-Role，老 token 没有该头时为 null，
     * 一律按普通用户拒绝。
     */
    public static void require(Integer role) {
        if (!Integer.valueOf(ROLE_ADMIN).equals(role)) {
            throw new BizException(ResultCode.FORBIDDEN.getCode(), "需要管理员权限");
        }
    }
}
