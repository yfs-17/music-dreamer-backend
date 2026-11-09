package com.music.admin.controller;

import cn.hutool.core.util.StrUtil;
import com.music.admin.client.InternalClient;
import com.music.admin.dto.AdminSongSaveDTO;
import com.music.admin.security.AdminGuard;
import com.music.admin.service.SongCountSyncService;
import com.music.admin.vo.AdminSongVO;
import com.music.common.constants.CommonConstants;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.R;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 歌曲管理：数据在 music 库，转发到 music-music 的内部接口。
 */
@RestController
@RequestMapping("/admin/music")
@RequiredArgsConstructor
public class AdminSongController {

    private static final String SERVICE = "music-music";

    private final InternalClient internalClient;
    private final SongCountSyncService songCountSyncService;

    @GetMapping("/list")
    public R<PageResult<AdminSongVO>> list(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            PageQuery query) {
        AdminGuard.require(role);

        Map<String, Object> params = new LinkedHashMap<>();
        params.put("pageNum", query.getPageNum());
        params.put("pageSize", query.getPageSize());
        if (StrUtil.isNotBlank(query.getKeyword())) {
            params.put("keyword", query.getKeyword());
        }
        return R.ok(internalClient.get(SERVICE, "/internal/song/page", params,
                new ParameterizedTypeReference<R<PageResult<AdminSongVO>>>() {
                }));
    }

    @PostMapping
    public R<AdminSongVO> create(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            @Valid @RequestBody AdminSongSaveDTO dto) {
        AdminGuard.require(role);
        AdminSongVO song = internalClient.post(SERVICE, "/internal/song", Map.of(), dto,
                new ParameterizedTypeReference<R<AdminSongVO>>() {
                });
        songCountSyncService.sync();
        return R.ok("发布成功", song);
    }

    @PutMapping("/{id}")
    public R<AdminSongVO> update(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            @PathVariable Long id,
            @Valid @RequestBody AdminSongSaveDTO dto) {
        AdminGuard.require(role);
        AdminSongVO song = internalClient.put(SERVICE, "/internal/song/" + id, Map.of(), dto,
                new ParameterizedTypeReference<R<AdminSongVO>>() {
                });
        songCountSyncService.sync();
        return R.ok("保存成功", song);
    }

    @PutMapping("/{id}/status")
    public R<Void> updateStatus(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            @PathVariable Long id,
            @RequestParam Integer status) {
        AdminGuard.require(role);
        internalClient.put(SERVICE, "/internal/song/" + id + "/status",
                Map.of("status", status), null, new ParameterizedTypeReference<R<Void>>() {
                });
        songCountSyncService.sync();
        return R.ok("状态已更新", null);
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            @PathVariable Long id) {
        AdminGuard.require(role);
        internalClient.exchangeDelete(SERVICE, "/internal/song/" + id,
                new ParameterizedTypeReference<R<Void>>() {
                });
        songCountSyncService.sync();
        return R.ok("已删除", null);
    }
}
