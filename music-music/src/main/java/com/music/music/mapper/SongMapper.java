package com.music.music.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.music.music.entity.Song;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface SongMapper extends BaseMapper<Song> {

    /** 看板用：所有未删除歌曲的累计播放量 */
    @Select("SELECT COALESCE(SUM(play_count), 0) FROM t_song WHERE is_deleted = 0")
    Long sumPlayCount();

    /** 按歌手统计上架作品数，用于同步 t_singer.song_count */
    @Select("SELECT singer_id, COUNT(*) AS cnt FROM t_song "
            + "WHERE status = 1 AND is_deleted = 0 GROUP BY singer_id")
    List<Map<String, Object>> countBySinger();

    /** 看板用：播放量最高的歌曲 */
    @Select("SELECT id, song_name, singer_name, cover_url, play_count FROM t_song "
            + "WHERE is_deleted = 0 ORDER BY play_count DESC, id ASC LIMIT #{limit}")
    List<Map<String, Object>> topSongs(@Param("limit") int limit);

    /** 看板用：按作品数与总播放量聚合的歌手排行 */
    @Select("SELECT singer_id, MAX(singer_name) AS singer_name, COUNT(*) AS song_count, "
            + "COALESCE(SUM(play_count), 0) AS play_count FROM t_song "
            + "WHERE is_deleted = 0 GROUP BY singer_id "
            + "ORDER BY song_count DESC, play_count DESC LIMIT #{limit}")
    List<Map<String, Object>> topSingers(@Param("limit") int limit);
}
