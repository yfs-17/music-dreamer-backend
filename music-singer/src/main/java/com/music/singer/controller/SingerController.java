package com.music.singer.controller;

import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.R;
import com.music.singer.service.SingerService;
import com.music.singer.vo.SingerVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 歌手查询接口。网关 StripPrefix=1 后到达本服务的路径是 /singer/**。
 *
 * <p>关注 / 取消关注属于用户关系数据，落在 music-like 的 t_like 表，
 * 不在本服务实现，避免歌手服务跨库写收藏关系。
 */
@RestController
@RequestMapping("/singer")
@RequiredArgsConstructor
public class SingerController {

    private final SingerService singerService;

    @GetMapping("/list")
    public R<PageResult<SingerVO>> list(PageQuery query) {
        return R.ok(singerService.page(query));
    }

    @GetMapping("/hot")
    public R<List<SingerVO>> hot(@RequestParam(defaultValue = "10") int limit) {
        return R.ok(singerService.hot(limit));
    }

    @GetMapping("/{id}")
    public R<SingerVO> detail(@PathVariable Long id) {
        return R.ok(singerService.detail(id));
    }
}
