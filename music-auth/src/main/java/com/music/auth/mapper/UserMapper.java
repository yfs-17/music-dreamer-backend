package com.music.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.music.auth.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 按天统计新增注册用户，供管理端看板使用。
     * DATE_FORMAT 直接返回字符串，避免 java.sql.Date 在不同 Jackson 配置下序列化格式不一致。
     */
    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m-%d') AS d, COUNT(*) AS cnt FROM t_user "
            + "WHERE is_deleted = 0 AND create_time >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY) "
            + "GROUP BY d ORDER BY d")
    List<Map<String, Object>> countRegisterTrend(@Param("days") int days);
}
