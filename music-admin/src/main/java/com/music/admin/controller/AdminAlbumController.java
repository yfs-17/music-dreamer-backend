package com.music.admin.controller;

import cn.hutool.core.util.StrUtil;
import com.music.admin.client.InternalClient;
import com.music.admin.dto.AdminAlbumSaveDTO;
import com.music.admin.security.AdminGuard;
import com.music.admin.vo.AdminAlbumVO;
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
 * 专辑管理：数据在 music 库，转发到 music-music 的内部接口。
 */
@RestController
@RequestMapping("/admin/album")
@RequiredArgsConstructor
public class AdminAlbumController {

    private static final String SERVICE = "music-music";

    private final InternalClient internalClient;

    @GetMapping("/list")
    public R<PageResult<AdminAlbumVO>> list(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            PageQuery query) {
        AdminGuard.require(role);

        Map<String, Object> params = new LinkedHashMap<>();
        params.put("pageNum", query.getPageNum());
        params.put("pageSize", query.getPageSize());
        if (StrUtil.isNotBlank(query.getKeyword())) {
            params.put("keyword", query.getKeyword());
        }
        return R.ok(internalClient.get(SERVICE, "/internal/album/page", params,
                new ParameterizedTypeReference<R<PageResult<AdminAlbumVO>>>() {
                }));
    }

    /** 歌曲表单的专辑下拉框用 */
    @GetMapping("/options")
    public R<List<AdminAlbumVO>> options(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role) {
        AdminGuard.require(role);
        return R.ok(internalClient.get(SERVICE, "/internal/album/options", Map.of(),
                new ParameterizedTypeReference<R<List<AdminAlbumVO>>>() {
                }));
    }

    @PostMapping
    public R<AdminAlbumVO> create(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            @Valid @RequestBody AdminAlbumSaveDTO dto) {
        AdminGuard.require(role);
        return R.ok("新增成功", internalClient.post(SERVICE, "/internal/album", Map.of(), dto,
                new ParameterizedTypeReference<R<AdminAlbumVO>>() {
                }));
    }

    @PutMapping("/{id}")
    public R<AdminAlbumVO> update(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            @PathVariable Long id,
            @Valid @RequestBody AdminAlbumSaveDTO dto) {
        AdminGuard.require(role);
        return R.ok("保存成功",
                internalClient.put(SERVICE, "/internal/album/" + id, Map.of(), dto,
                        new ParameterizedTypeReference<R<AdminAlbumVO>>() {
                        }));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            @PathVariable Long id) {
        AdminGuard.require(role);
        internalClient.exchangeDelete(SERVICE, "/internal/album/" + id,
                new ParameterizedTypeReference<R<Void>>() {
                });
        return R.ok("已删除", null);
    }
}
