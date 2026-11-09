package com.music.like.controller;

import com.music.common.core.R;
import com.music.like.mapper.UserLikeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端统计接口，仅供 music-admin 服务间调用。
 * /internal/** 由 InternalApiFilter 校验共享密钥，网关不会路由这些路径。
 */
@RestController
@RequestMapping("/internal/like")
@RequiredArgsConstructor
public class InternalLikeController {

    private final UserLikeMapper userLikeMapper;

    /** 看板用：真实收藏记录数（t_like） */
    @GetMapping("/count")
    public R<Long> count() {
        return R.ok(userLikeMapper.selectCount(null));
    }
}
