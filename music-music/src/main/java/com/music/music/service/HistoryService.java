package com.music.music.service;

import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.music.dto.PlayRecordDTO;
import com.music.music.vo.HistoryVO;

public interface HistoryService {

    /** 当前用户的收听历史，按播放时间倒序 */
    PageResult<HistoryVO> page(Long userId, PageQuery query);

    /** 记录一次收听，并把歌曲播放量 +1 */
    void record(Long userId, PlayRecordDTO dto);
}
