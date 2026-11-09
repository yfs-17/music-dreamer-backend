package com.music.admin.vo;

import com.music.admin.dto.dashboard.DashboardStatsDTO;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 后台数据总览，对应前端 api/admin.ts 的 DashboardOverview。
 *
 * <p>所有字段都由 music-auth / music-music / music-singer / music-list /
 * music-like / music-msg 的内部统计接口实时聚合，不缓存、不兜造数据。
 */
@Data
public class DashboardOverviewVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /* ------------------------------ 核心指标 ------------------------------ */

    /** 用户总数（不含逻辑删除） */
    private long userCount;
    /** 上架歌曲数 */
    private long songCount;
    /** 上架歌手数 */
    private long singerCount;
    /** 公开歌单数 */
    private long playlistCount;
    /** 累计播放量（t_song.play_count 之和） */
    private long playCount;
    /** 真实收藏记录数（t_like） */
    private long likeCount;
    /** 专辑数 */
    private long albumCount;
    /** 站内消息总数（t_message） */
    private long messageCount;
    /** 公告数（不含逻辑删除） */
    private long noticeCount;

    /* ------------------------------ 明细分布 ------------------------------ */

    private long disabledUserCount;
    private long adminCount;
    private long totalSongCount;
    private long disabledSongCount;
    private long totalPlaylistCount;
    private long publicPlaylistCount;
    private long privatePlaylistCount;

    /* ------------------------------ 图表数据 ------------------------------ */

    /** 近 N 天每日注册用户数，缺失日期已补 0 */
    private List<DashboardStatsDTO.TrendPoint> userTrend;
    /** 近 N 天每日真实播放次数，缺失日期已补 0 */
    private List<DashboardStatsDTO.TrendPoint> playTrend;
    /** 播放量最高的歌曲 */
    private List<DashboardStatsDTO.TopSong> topSongs;
    /** 作品数最多的歌手 */
    private List<DashboardStatsDTO.TopSinger> topSingers;
    /** 播放量最高的公开歌单 */
    private List<DashboardStatsDTO.TopPlaylist> topPlaylists;
    /** 最近注册的用户 */
    private List<DashboardStatsDTO.RecentUser> recentUsers;
}
