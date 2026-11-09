package com.music.music.controller;

import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.R;
import com.music.music.dto.AlbumSaveDTO;
import com.music.music.service.AdminAlbumService;
import com.music.music.vo.AlbumVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理端专辑接口，仅供 music-admin 服务间调用。
 */
@RestController
@RequestMapping("/internal/album")
@RequiredArgsConstructor
public class InternalAlbumController {

    private final AdminAlbumService adminAlbumService;

    @GetMapping("/page")
    public R<PageResult<AlbumVO>> page(PageQuery query) {
        return R.ok(adminAlbumService.page(query));
    }

    /** 歌曲表单的专辑下拉框用 */
    @GetMapping("/options")
    public R<List<AlbumVO>> options() {
        return R.ok(adminAlbumService.options());
    }

    @PostMapping
    public R<AlbumVO> create(@Valid @RequestBody AlbumSaveDTO dto) {
        return R.ok("新增成功", adminAlbumService.create(dto));
    }

    @PutMapping("/{id}")
    public R<AlbumVO> update(@PathVariable Long id, @Valid @RequestBody AlbumSaveDTO dto) {
        return R.ok("保存成功", adminAlbumService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        adminAlbumService.delete(id);
        return R.ok("已删除", null);
    }
}
