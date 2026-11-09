package com.music.like.service;

import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.like.dto.LikeToggleDTO;
import com.music.like.vo.LikeRecordVO;

import java.util.List;
import java.util.Map;

public interface LikeService {

    /**
     * 切换收藏状态：已收藏则取消，未收藏则新增。
     *
     * @return 操作后的状态，true 表示现在已收藏
     */
    boolean toggle(Long userId, LikeToggleDTO dto);

    /** 我的收藏，targetType 为空时返回全部类型 */
    PageResult<LikeRecordVO> page(Long userId, Integer targetType, PageQuery query);

    /** 查询某个目标是否已收藏 */
    boolean status(Long userId, Long targetId, Integer targetType);

    /**
     * 批量查询收藏状态，返回 targetId -> 是否已收藏。
     * 用于歌曲列表一次性渲染星标，避免逐条请求。
     */
    Map<Long, Boolean> statusBatch(Long userId, List<Long> targetIds, Integer targetType);
}
