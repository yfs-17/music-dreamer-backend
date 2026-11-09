package com.music.music.service;

import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.music.dto.DownloadCreateDTO;
import com.music.music.vo.DownloadVO;

public interface DownloadService {

    /** 当前用户的下载记录，按下载时间倒序 */
    PageResult<DownloadVO> page(Long userId, PageQuery query);

    /** 记录一次下载；同一首歌重复下载只更新时间，不产生重复记录 */
    DownloadVO record(Long userId, DownloadCreateDTO dto);

    /** 删除当前用户的一条下载记录 */
    void remove(Long userId, Long songId);

    /** 清空当前用户的全部下载记录 */
    void clear(Long userId);
}
