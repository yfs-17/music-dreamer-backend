package com.music.admin.controller;

import com.music.admin.client.InternalClient;
import com.music.admin.dto.dashboard.DashboardStatsDTO;
import com.music.admin.mapper.NoticeMapper;
import com.music.admin.security.AdminGuard;
import com.music.admin.vo.DashboardOverviewVO;
import com.music.common.constants.CommonConstants;
import com.music.common.core.R;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

@Slf4j
@RestController
@RequestMapping("/admin/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private static final int MIN_DAYS = 1;
    private static final int MAX_DAYS = 90;

    private final InternalClient internalClient;
    private final NoticeMapper noticeMapper;

    /**
     * 管理端数据总览。
     *
     * <p>每一项都通过内部接口从对应服务实时查询，没有本地缓存或前端兜底假数据。
     * days 控制趋势图区间（1-90 天），默认 30 天。
     */
    @GetMapping("/overview")
    public R<DashboardOverviewVO> overview(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            @RequestParam(defaultValue = "30") int days) {
        AdminGuard.require(role);
        int range = Math.min(Math.max(days, MIN_DAYS), MAX_DAYS);

        DashboardStatsDTO.UserStats userStats = safe(() -> internalClient.get("music-auth",
                "/internal/user/stats", Map.of("days", range),
                new ParameterizedTypeReference<R<DashboardStatsDTO.UserStats>>() {
                }), new DashboardStatsDTO.UserStats());

        DashboardStatsDTO.SongStats songStats = safe(() -> internalClient.get("music-music",
                "/internal/song/overview", Map.of("days", range),
                new ParameterizedTypeReference<R<DashboardStatsDTO.SongStats>>() {
                }), new DashboardStatsDTO.SongStats());

        DashboardStatsDTO.PlaylistStats playlistStats = safe(() -> internalClient.get("music-list",
                "/internal/playlist/overview", Map.of(),
                new ParameterizedTypeReference<R<DashboardStatsDTO.PlaylistStats>>() {
                }), new DashboardStatsDTO.PlaylistStats());

        DashboardOverviewVO vo = new DashboardOverviewVO();

        vo.setUserCount(userStats.getUserCount());
        vo.setDisabledUserCount(userStats.getDisabledUserCount());
        vo.setAdminCount(userStats.getAdminCount());
        vo.setUserTrend(fillTrend(userStats.getRegisterTrend(), range));
        vo.setRecentUsers(nullToEmpty(userStats.getRecentUsers()));

        vo.setSongCount(songStats.getSongCount());
        vo.setTotalSongCount(songStats.getTotalSongCount());
        vo.setDisabledSongCount(songStats.getDisabledSongCount());
        vo.setPlayCount(songStats.getPlayCount());
        vo.setAlbumCount(songStats.getAlbumCount());
        vo.setPlayTrend(fillTrend(songStats.getPlayTrend(), range));
        vo.setTopSongs(nullToEmpty(songStats.getTopSongs()));
        vo.setTopSingers(nullToEmpty(songStats.getTopSingers()));

        vo.setPlaylistCount(playlistStats.getPublicCount());
        vo.setTotalPlaylistCount(playlistStats.getTotalCount());
        vo.setPublicPlaylistCount(playlistStats.getPublicCount());
        vo.setPrivatePlaylistCount(playlistStats.getPrivateCount());
        vo.setTopPlaylists(nullToEmpty(playlistStats.getTopPlaylists()));

        vo.setSingerCount(safe(() -> internalClient.get("music-singer", "/internal/singer/count",
                Map.of(), new ParameterizedTypeReference<R<Long>>() {
                }), 0L));
        vo.setLikeCount(safe(() -> internalClient.get("music-like", "/internal/like/count",
                Map.of(), new ParameterizedTypeReference<R<Long>>() {
                }), 0L));
        vo.setMessageCount(safe(() -> internalClient.get("music-msg", "/internal/message/count",
                Map.of(), new ParameterizedTypeReference<R<Long>>() {
                }), 0L));
        vo.setNoticeCount(safe(() -> noticeMapper.selectCount(null), 0L));

        return R.ok(vo);
    }

    /**
     * 下游只返回有数据的天，这里补齐整个区间，图表横轴才是连续的。
     */
    private List<DashboardStatsDTO.TrendPoint> fillTrend(
            List<DashboardStatsDTO.TrendPoint> raw, int days) {
        Map<String, Long> byDate = new HashMap<>();
        if (raw != null) {
            for (DashboardStatsDTO.TrendPoint point : raw) {
                if (point != null && point.getDate() != null) {
                    byDate.merge(point.getDate(), point.getCount(), Long::sum);
                }
            }
        }

        LocalDate today = LocalDate.now();
        List<DashboardStatsDTO.TrendPoint> trend = new ArrayList<>(days);
        for (int i = days - 1; i >= 0; i--) {
            String date = today.minusDays(i).toString();
            trend.add(DashboardStatsDTO.TrendPoint.of(date, byDate.getOrDefault(date, 0L)));
        }
        return trend;
    }

    private <T> List<T> nullToEmpty(List<T> list) {
        return list == null ? Collections.emptyList() : list;
    }

    /**
     * 单个服务不可用不应让整个看板 500 —— 缺哪块就把哪块显示为 0。
     */
    private <T> T safe(Supplier<T> supplier, T fallback) {
        try {
            return supplier.get();
        } catch (Exception e) {
            log.warn("看板数据获取失败: {}", e.getMessage());
            return fallback;
        }
    }
}
