package com.music.music.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.R;
import com.music.music.dto.SongSaveDTO;
import com.music.music.entity.Song;
import com.music.music.mapper.AlbumMapper;
import com.music.music.mapper.HistoryMapper;
import com.music.music.mapper.SongMapper;
import com.music.music.service.AdminSongService;
import com.music.music.vo.SongVO;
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

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 管理端歌曲接口，仅供 music-admin 服务间调用。
 */
@RestController
@RequestMapping("/internal/song")
@RequiredArgsConstructor
public class InternalSongController {

    private static final int STATUS_ENABLED = 1;

    private final SongMapper songMapper;
    private final HistoryMapper historyMapper;
    private final AlbumMapper albumMapper;
    private final AdminSongService adminSongService;

    /* ------------------------------ 统计 ------------------------------ */

    /** 看板用：上架歌曲数与累计播放量 */
    @GetMapping("/stats")
    public R<Map<String, Long>> stats() {
        long songCount = songMapper.selectCount(Wrappers.<Song>lambdaQuery()
                .eq(Song::getStatus, STATUS_ENABLED));
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("songCount", songCount);
        stats.put("playCount", songMapper.sumPlayCount());
        return R.ok(stats);
    }

    /** 看板总览：歌曲/专辑规模、真实播放趋势、热门歌曲与歌手排行 */
    @GetMapping("/overview")
    public R<Map<String, Object>> overview(@RequestParam(defaultValue = "30") int days) {
        int range = Math.min(Math.max(days, 1), 90);

        long totalSongCount = songMapper.selectCount(null);
        long enabledSongCount = songMapper.selectCount(Wrappers.<Song>lambdaQuery()
                .eq(Song::getStatus, STATUS_ENABLED));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalSongCount", totalSongCount);
        result.put("songCount", enabledSongCount);
        result.put("disabledSongCount", totalSongCount - enabledSongCount);
        result.put("playCount", songMapper.sumPlayCount());
        result.put("albumCount", albumMapper.selectCount(null));
        result.put("playTrend", historyMapper.countPlayTrend(range - 1).stream()
                .map(row -> {
                    Map<String, Object> point = new LinkedHashMap<>();
                    point.put("date", String.valueOf(row.get("d")));
                    point.put("count", ((Number) row.get("cnt")).longValue());
                    return point;
                })
                .toList());
        result.put("topSongs", songMapper.topSongs(10).stream().map(this::toTopSong).toList());
        result.put("topSingers", songMapper.topSingers(10).stream().map(this::toTopSinger).toList());
        return R.ok(result);
    }

    private Map<String, Object> toTopSong(Map<String, Object> row) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", ((Number) row.get("id")).longValue());
        item.put("songName", row.get("song_name"));
        item.put("singerName", row.get("singer_name"));
        item.put("coverUrl", row.get("cover_url"));
        item.put("playCount", ((Number) row.get("play_count")).longValue());
        return item;
    }

    private Map<String, Object> toTopSinger(Map<String, Object> row) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("singerId", ((Number) row.get("singer_id")).longValue());
        item.put("singerName", row.get("singer_name"));
        item.put("songCount", ((Number) row.get("song_count")).longValue());
        item.put("playCount", ((Number) row.get("play_count")).longValue());
        return item;
    }

    /** 按歌手统计上架作品数，admin 用它同步歌手的 song_count */
    @GetMapping("/count-by-singer")
    public R<Map<Long, Long>> countBySinger() {
        Map<Long, Long> counts = new LinkedHashMap<>();
        for (Map<String, Object> row : songMapper.countBySinger()) {
            Long singerId = ((Number) row.get("singer_id")).longValue();
            Long count = ((Number) row.get("cnt")).longValue();
            counts.put(singerId, count);
        }
        return R.ok(counts);
    }

    /* ------------------------------ 管理 ------------------------------ */

    /** 包含下架歌曲 */
    @GetMapping("/page")
    public R<PageResult<SongVO>> page(PageQuery query) {
        return R.ok(adminSongService.page(query));
    }

    @PostMapping
    public R<SongVO> create(@Valid @RequestBody SongSaveDTO dto) {
        return R.ok("发布成功", adminSongService.create(dto));
    }

    @PutMapping("/{id}")
    public R<SongVO> update(@PathVariable Long id, @Valid @RequestBody SongSaveDTO dto) {
        return R.ok("保存成功", adminSongService.update(id, dto));
    }

    @PutMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        adminSongService.updateStatus(id, status);
        return R.ok("状态已更新", null);
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        adminSongService.delete(id);
        return R.ok("已删除", null);
    }
}
