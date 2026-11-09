package com.music.music.controller;

import com.music.common.core.R;
import com.music.music.service.BannerService;
import com.music.music.vo.BannerVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 首页推荐位。公开只读接口，未登录访客也能看到。
 */
@RestController
@RequestMapping("/music/banner")
@RequiredArgsConstructor
public class BannerController {

    private final BannerService bannerService;

    @GetMapping("/list")
    public R<List<BannerVO>> list() {
        return R.ok(bannerService.list());
    }
}
