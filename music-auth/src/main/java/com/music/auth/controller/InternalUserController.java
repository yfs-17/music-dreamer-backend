package com.music.auth.controller;

import com.music.auth.service.AdminUserService;
import com.music.auth.vo.AdminUserVO;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端用户接口，仅供 music-admin 通过服务间调用。
 * /internal/** 由 InternalApiFilter 校验共享密钥，网关不会路由这些路径。
 */
@RestController
@RequestMapping("/internal/user")
@RequiredArgsConstructor
public class InternalUserController {

    private final AdminUserService adminUserService;

    @GetMapping("/page")
    public R<PageResult<AdminUserVO>> page(PageQuery query) {
        return R.ok(adminUserService.page(query));
    }

    @GetMapping("/count")
    public R<Long> count() {
        return R.ok(adminUserService.count());
    }

    /** 管理端看板：用户总数、状态分布、注册趋势与最近注册用户 */
    @GetMapping("/stats")
    public R<java.util.Map<String, Object>> stats(
            @RequestParam(defaultValue = "30") int days) {
        return R.ok(adminUserService.stats(days));
    }

    /** 广播消息用：全部用户 ID */
    @GetMapping("/ids")
    public R<java.util.List<Long>> allIds() {
        return R.ok(adminUserService.allIds());
    }

    @PutMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        adminUserService.updateStatus(id, status);
        return R.ok("状态已更新", null);
    }

    @PutMapping("/{id}/role")
    public R<Void> updateRole(@PathVariable Long id, @RequestParam Integer role) {
        adminUserService.updateRole(id, role);
        return R.ok("角色已更新", null);
    }
}
