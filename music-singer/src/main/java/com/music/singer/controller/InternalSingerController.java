package com.music.singer.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.R;
import com.music.singer.dto.SingerSaveDTO;
import com.music.singer.entity.Singer;
import com.music.singer.mapper.SingerMapper;
import com.music.singer.service.AdminSingerService;
import com.music.singer.vo.SingerVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理端歌手接口，仅供 music-admin 服务间调用。
 */
@RestController
@RequestMapping("/internal/singer")
@RequiredArgsConstructor
public class InternalSingerController {

    private static final int STATUS_ENABLED = 1;

    private final SingerMapper singerMapper;
    private final AdminSingerService adminSingerService;

    @GetMapping("/count")
    public R<Long> count() {
        return R.ok(singerMapper.selectCount(Wrappers.<Singer>lambdaQuery()
                .eq(Singer::getStatus, STATUS_ENABLED)));
    }

    /** 下拉框用：全部歌手（含下架，前端会标注状态），按名称排序 */
    @GetMapping("/options")
    public R<List<SingerVO>> options() {
        return R.ok(singerMapper.selectList(Wrappers.<Singer>lambdaQuery()
                        .orderByAsc(Singer::getSingerName)
                        .orderByAsc(Singer::getId))
                .stream()
                .map(SingerVO::from)
                .toList());
    }

    /** 包含下架歌手 */
    @GetMapping("/page")
    public R<PageResult<SingerVO>> page(PageQuery query) {
        return R.ok(adminSingerService.page(query));
    }

    @PostMapping
    public R<SingerVO> create(@Valid @RequestBody SingerSaveDTO dto) {
        return R.ok("新增成功", adminSingerService.create(dto));
    }

    @PutMapping("/{id}")
    public R<SingerVO> update(@PathVariable Long id, @Valid @RequestBody SingerSaveDTO dto) {
        return R.ok("保存成功", adminSingerService.update(id, dto));
    }

    @PutMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        adminSingerService.updateStatus(id, status);
        return R.ok("状态已更新", null);
    }

    /** 同步作品数（绝对值） */
    @PutMapping("/{id}/song-count")
    public R<Void> updateSongCount(@PathVariable Long id, @RequestParam Integer count) {
        adminSingerService.updateSongCount(id, count);
        return R.ok("作品数已同步", null);
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        adminSingerService.delete(id);
        return R.ok("已删除", null);
    }
}
