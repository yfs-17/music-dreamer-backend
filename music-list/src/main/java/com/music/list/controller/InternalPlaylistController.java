package com.music.list.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.R;
import com.music.list.entity.Playlist;
import com.music.list.mapper.PlaylistMapper;
import com.music.list.service.AdminPlaylistService;
import com.music.list.vo.PlaylistVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 管理端歌单接口，仅供 music-admin 服务间调用。
 */
@RestController
@RequestMapping("/internal/playlist")
@RequiredArgsConstructor
public class InternalPlaylistController {

    private static final int PUBLIC = 1;

    private final PlaylistMapper playlistMapper;
    private final AdminPlaylistService adminPlaylistService;

    @GetMapping("/count")
    public R<Long> count() {
        return R.ok(playlistMapper.selectCount(Wrappers.<Playlist>lambdaQuery()
                .eq(Playlist::getIsPublic, PUBLIC)));
    }

    /** 看板总览：公开/私密分布与热门歌单排行 */
    @GetMapping("/overview")
    public R<Map<String, Object>> overview() {
        long totalCount = playlistMapper.selectCount(null);
        long publicCount = playlistMapper.selectCount(Wrappers.<Playlist>lambdaQuery()
                .eq(Playlist::getIsPublic, PUBLIC));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalCount", totalCount);
        result.put("publicCount", publicCount);
        result.put("privateCount", totalCount - publicCount);
        result.put("topPlaylists", playlistMapper.topPlaylists(10).stream()
                .map(row -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", ((Number) row.get("id")).longValue());
                    item.put("title", row.get("title"));
                    item.put("creatorNickname", row.get("creator_nickname"));
                    item.put("coverUrl", row.get("cover_url"));
                    item.put("playCount", ((Number) row.get("play_count")).longValue());
                    item.put("songCount", ((Number) row.get("song_count")).longValue());
                    return item;
                })
                .toList());
        return R.ok(result);
    }

    /** 包含私密歌单 */
    @GetMapping("/page")
    public R<PageResult<PlaylistVO>> page(PageQuery query) {
        return R.ok(adminPlaylistService.page(query));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        adminPlaylistService.delete(id);
        return R.ok("已删除", null);
    }
}
