package com.music.admin.controller;

import cn.hutool.core.util.StrUtil;
import com.music.admin.client.InternalClient;
import com.music.admin.security.AdminGuard;
import com.music.admin.vo.AdminUserVO;
import com.music.common.constants.CommonConstants;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.R;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 用户管理：数据在 auth 库，admin 通过内部接口读取和修改，不跨库直连。
 */
@RestController
@RequestMapping("/admin/user")
@RequiredArgsConstructor
public class AdminUserController {

    private final InternalClient internalClient;

    @GetMapping("/list")
    public R<PageResult<AdminUserVO>> list(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            PageQuery query) {
        AdminGuard.require(role);

        Map<String, Object> params = new LinkedHashMap<>();
        params.put("pageNum", query.getPageNum());
        params.put("pageSize", query.getPageSize());
        if (StrUtil.isNotBlank(query.getKeyword())) {
            params.put("keyword", query.getKeyword());
        }
        return R.ok(internalClient.get("music-auth", "/internal/user/page", params,
                new ParameterizedTypeReference<R<PageResult<AdminUserVO>>>() {
                }));
    }

    @PutMapping("/{id}/status")
    public R<Void> updateStatus(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            @PathVariable Long id,
            @RequestParam Integer status) {
        AdminGuard.require(role);
        internalClient.put("music-auth", "/internal/user/" + id + "/status",
                Map.of("status", status), null, new ParameterizedTypeReference<R<Void>>() {
                });
        return R.ok("状态已更新", null);
    }

    @PutMapping("/{id}/role")
    public R<Void> updateRole(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            @PathVariable Long id,
            @RequestParam Integer newRole) {
        AdminGuard.require(role);
        internalClient.put("music-auth", "/internal/user/" + id + "/role",
                Map.of("role", newRole), null, new ParameterizedTypeReference<R<Void>>() {
                });
        return R.ok("角色已更新", null);
    }
}
