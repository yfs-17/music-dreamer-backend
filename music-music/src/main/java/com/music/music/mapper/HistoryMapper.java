package com.music.music.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.music.music.entity.History;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface HistoryMapper extends BaseMapper<History> {

    /**
     * 按天统计真实播放次数（以 t_history 记录为准）。
     * 这里统计的是收听事件数，不是 t_song.play_count 的累计快照。
     */
    @Select("SELECT DATE_FORMAT(play_time, '%Y-%m-%d') AS d, COUNT(*) AS cnt FROM t_history "
            + "WHERE play_time >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY) "
            + "GROUP BY d ORDER BY d")
    List<Map<String, Object>> countPlayTrend(@Param("days") int days);
}
