package com.music.music.controller;

import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.R;
import com.music.music.service.SongService;
import com.music.music.vo.SongVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 歌曲相关接口。网关 StripPrefix=1 后到达本服务的路径是 /music/song/**，
 * 前端调用时写 /api/music/song/**。
 */
@RestController
@RequestMapping("/music/song")
@RequiredArgsConstructor
public class SongController {

    private final SongService songService;

    /**
     * @param singerId 可选，歌手详情页查作品
     * @param albumId  可选，专辑详情页查曲目
     */
    @GetMapping("/list")
    public R<PageResult<SongVO>> list(
            PageQuery query,
            @RequestParam(required = false) Long singerId,
            @RequestParam(required = false) Long albumId) {
        return R.ok(songService.page(query, singerId, albumId));
    }

    @GetMapping("/search")
    public R<PageResult<SongVO>> search(PageQuery query) {
        return R.ok(songService.search(query));
    }

    @GetMapping("/hot")
    public R<List<SongVO>> hot(@RequestParam(defaultValue = "20") int limit) {
        return R.ok(songService.hot(limit));
    }

    @GetMapping("/recommend")
    public R<List<SongVO>> recommend(@RequestParam(defaultValue = "10") int limit) {
        return R.ok(songService.recommend(limit));
    }

    /** 榜单：type = hot（播放量）/ new（上架时间）/ like（收藏数） */
    @GetMapping("/rank")
    public R<List<SongVO>> rank(
            @RequestParam(defaultValue = "hot") String type,
            @RequestParam(defaultValue = "20") int limit) {
        return R.ok(songService.rank(type, limit));
    }

    /**
     * 按 ID 批量查询歌曲，给「我喜欢音乐 / 我的收藏」一次性补齐播放所需字段。
     * 例：/music/song/batch?ids=1,2,3
     */
    @GetMapping("/batch")
    public R<List<SongVO>> batch(@RequestParam List<Long> ids) {
        return R.ok(songService.listByIds(ids));
    }

    /** 放在最后声明不影响匹配：Spring 会优先命中 /list、/hot 这些精确路径 */
    @GetMapping("/{id}")
    public R<SongVO> detail(@PathVariable Long id) {
        return R.ok(songService.detail(id));
    }
}
