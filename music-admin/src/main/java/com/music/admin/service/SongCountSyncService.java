package com.music.admin.service;

import com.music.admin.client.InternalClient;
import com.music.common.core.R;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 歌曲增删改后同步歌手的 song_count。
 *
 * <p>t_singer.song_count 是冗余统计，拆库后 singer 服务看不到 song 表。
 * 这里由 admin 聚合两个服务：先统计 music 库的上架作品数，再逐歌手写回 singer 库。
 * 数据量小，采用全量同步；任一步失败只记日志，不影响歌曲操作本身。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SongCountSyncService {

    private final InternalClient internalClient;

    public void sync() {
        Map<String, Long> counts;
        try {
            counts = internalClient.get("music-music", "/internal/song/count-by-singer", Map.of(),
                    new ParameterizedTypeReference<R<Map<String, Long>>>() {
                    });
        } catch (Exception e) {
            log.warn("获取歌手作品数失败: {}", e.getMessage());
            return;
        }

        counts.forEach((singerId, count) -> {
            try {
                internalClient.put("music-singer", "/internal/singer/" + singerId + "/song-count",
                        Map.of("count", count), null,
                        new ParameterizedTypeReference<R<Void>>() {
                        });
            } catch (Exception e) {
                log.warn("同步歌手作品数失败: singerId={}, error={}", singerId, e.getMessage());
            }
        });
    }
}
