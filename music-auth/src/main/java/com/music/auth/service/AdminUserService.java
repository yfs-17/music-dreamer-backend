package com.music.auth.service;

import com.music.auth.vo.AdminUserVO;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;

public interface AdminUserService {

    /** 管理端用户分页，keyword 匹配用户名 / 昵称 / 邮箱 / 手机号 */
    PageResult<AdminUserVO> page(PageQuery query);

    /** 用户总数（不含逻辑删除） */
    long count();

    /**
     * 管理端看板统计：总数、禁用数、管理员数、近 N 天注册趋势、最近注册用户。
     * 全部来自 t_user 实时聚合，不返回估算值。
     */
    java.util.Map<String, Object> stats(int days);

    /** 全部用户 ID，广播消息时用 */
    java.util.List<Long> allIds();

    /** 启用 / 禁用；status 只允许 0 或 1 */
    void updateStatus(Long id, Integer status);

    /** 修改角色；role 只允许 1-3 */
    void updateRole(Long id, Integer role);
}
