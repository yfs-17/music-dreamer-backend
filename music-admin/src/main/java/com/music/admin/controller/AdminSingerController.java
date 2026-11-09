package com.music.admin.controller;

import cn.hutool.core.util.StrUtil;
import com.music.admin.client.InternalClient;
import com.music.admin.dto.AdminSingerSaveDTO;
import com.music.admin.security.AdminGuard;
import com.music.admin.vo.AdminSingerVO;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 歌手管理：数据在 singer 库，转发到 music-singer 的内部接口。
 */
@RestController
@RequestMapping("/admin/singer")
@RequiredArgsConstructor
public class AdminSingerController {

    private static final String SERVICE = "music-singer";

    private final InternalClient internalClient;

    @GetMapping("/list")
    public R<PageResult<AdminSingerVO>> list(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            PageQuery query) {
        AdminGuard.require(role);

        Map<String, Object> params = new LinkedHashMap<>();
        params.put("pageNum", query.getPageNum());
        params.put("pageSize", query.getPageSize());
        if (StrUtil.isNotBlank(query.getKeyword())) {
            params.put("keyword", query.getKeyword());
        }
        return R.ok(internalClient.get(SERVICE, "/internal/singer/page", params,
                new ParameterizedTypeReference<R<PageResult<AdminSingerVO>>>() {
                }));
    }

    /** 下拉框用：全部歌手（含下架） */
    @GetMapping("/options")
    public R<List<AdminSingerVO>> options(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role) {
        AdminGuard.require(role);
        return R.ok(internalClient.get(SERVICE, "/internal/singer/options", Map.of(),
                new ParameterizedTypeReference<R<List<AdminSingerVO>>>() {
                }));
    }

    @PostMapping
    public R<AdminSingerVO> create(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            @Valid @RequestBody AdminSingerSaveDTO dto) {
        AdminGuard.require(role);
        return R.ok("新增成功", internalClient.post(SERVICE, "/internal/singer", Map.of(), dto,
                new ParameterizedTypeReference<R<AdminSingerVO>>() {
                }));
    }

    @PutMapping("/{id}")
    public R<AdminSingerVO> update(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            @PathVariable Long id,
            @Valid @RequestBody AdminSingerSaveDTO dto) {
        AdminGuard.require(role);
        return R.ok("保存成功", internalClient.put(SERVICE, "/internal/singer/" + id, Map.of(), dto,
                new ParameterizedTypeReference<R<AdminSingerVO>>() {
                }));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            @PathVariable Long id) {
        AdminGuard.require(role);
        internalClient.exchangeDelete(SERVICE, "/internal/singer/" + id,
                new ParameterizedTypeReference<R<Void>>() {
                });
        return R.ok("已删除", null);
    }
}
