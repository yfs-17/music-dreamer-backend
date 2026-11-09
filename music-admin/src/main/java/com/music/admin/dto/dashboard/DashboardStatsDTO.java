package com.music.admin.dto.dashboard;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 下游服务返回的看板统计结构。
 *
 * <p>字段名与各服务 /internal/** 接口返回的 JSON 保持一致，
 * 由 InternalClient 直接用 Jackson 反序列化。所有值都来自数据库实时聚合。
 */
public final class DashboardStatsDTO {

    private DashboardStatsDTO() {
    }

    /** music-auth /internal/user/stats */
    @Data
    public static class UserStats implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private long userCount;
        private long disabledUserCount;
        private long adminCount;
        private List<TrendPoint> registerTrend;
        private List<RecentUser> recentUsers;
    }

    /** music-music /internal/song/overview */
    @Data
    public static class SongStats implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private long totalSongCount;
        private long songCount;
        private long disabledSongCount;
        private long playCount;
        private long albumCount;
        private List<TrendPoint> playTrend;
        private List<TopSong> topSongs;
        private List<TopSinger> topSingers;
    }

    /** music-list /internal/playlist/overview */
    @Data
    public static class PlaylistStats implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private long totalCount;
        private long publicCount;
        private long privateCount;
        private List<TopPlaylist> topPlaylists;
    }

    /** 按天统计的一个点（date 为 yyyy-MM-dd） */
    @Data
    public static class TrendPoint implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private String date;
        private long count;

        public static TrendPoint of(String date, long count) {
            TrendPoint point = new TrendPoint();
            point.setDate(date);
            point.setCount(count);
            return point;
        }
    }

    @Data
    public static class TopSong implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private Long id;
        private String songName;
        private String singerName;
        private String coverUrl;
        private long playCount;
    }

    @Data
    public static class TopSinger implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private Long singerId;
        private String singerName;
        private long songCount;
        private long playCount;
    }

    @Data
    public static class TopPlaylist implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private Long id;
        private String title;
        private String creatorNickname;
        private String coverUrl;
        private long playCount;
        private long songCount;
    }

    @Data
    public static class RecentUser implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private Long id;
        private String username;
        private String nickname;
        private String createTime;
    }
}
