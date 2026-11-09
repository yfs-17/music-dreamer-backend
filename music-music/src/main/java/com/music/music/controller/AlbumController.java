package com.music.music.controller;

import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.R;
import com.music.music.service.AlbumService;
import com.music.music.vo.AlbumVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/music/album")
@RequiredArgsConstructor
public class AlbumController {

    private final AlbumService albumService;

    @GetMapping("/list")
    public R<PageResult<AlbumVO>> list(
            PageQuery query,
            @RequestParam(required = false) Long singerId) {
        return R.ok(albumService.page(query, singerId));
    }

    @GetMapping("/{id}")
    public R<AlbumVO> detail(@PathVariable Long id) {
        return R.ok(albumService.detail(id));
    }
}
