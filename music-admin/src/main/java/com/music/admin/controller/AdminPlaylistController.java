package com.music.admin.controller;

import cn.hutool.core.util.StrUtil;
import com.music.admin.client.InternalClient;
import com.music.admin.security.AdminGuard;
import com.music.admin.vo.AdminPlaylistVO;
import com.music.common.constants.CommonConstants;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.R;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 歌单管理：数据在 list 库，转发到 music-list 的内部接口。
 */
@RestController
@RequestMapping("/admin/playlist")
@RequiredArgsConstructor
public class AdminPlaylistController {

    private static final String SERVICE = "music-list";

    private final InternalClient internalClient;

    @GetMapping("/list")
    public R<PageResult<AdminPlaylistVO>> list(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            PageQuery query) {
        AdminGuard.require(role);

        Map<String, Object> params = new LinkedHashMap<>();
        params.put("pageNum", query.getPageNum());
        params.put("pageSize", query.getPageSize());
        if (StrUtil.isNotBlank(query.getKeyword())) {
            params.put("keyword", query.getKeyword());
        }
        return R.ok(internalClient.get(SERVICE, "/internal/playlist/page", params,
                new ParameterizedTypeReference<R<PageResult<AdminPlaylistVO>>>() {
                }));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            @PathVariable Long id) {
        AdminGuard.require(role);
        internalClient.exchangeDelete(SERVICE, "/internal/playlist/" + id,
                new ParameterizedTypeReference<R<Void>>() {
                });
        return R.ok("已删除", null);
    }
}
