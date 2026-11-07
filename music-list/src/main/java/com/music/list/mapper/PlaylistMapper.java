package com.music.list.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.music.list.entity.Playlist;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface PlaylistMapper extends BaseMapper<Playlist> {

    /** 看板用：播放量最高的公开歌单 */
    @Select("SELECT id, title, creator_nickname, cover_url, play_count, song_count "
            + "FROM t_playlist WHERE is_deleted = 0 AND is_public = 1 "
            + "ORDER BY play_count DESC, id ASC LIMIT #{limit}")
    List<Map<String, Object>> topPlaylists(@Param("limit") int limit);
}
