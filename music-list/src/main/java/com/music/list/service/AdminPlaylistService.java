package com.music.list.service;

import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.list.vo.PlaylistVO;

public interface AdminPlaylistService {

    /** 管理端分页：包含私密歌单 */
    PageResult<PlaylistVO> page(PageQuery query);

    /** 管理员删除任意歌单（逻辑删除）并清理关联歌曲 */
    void delete(Long id);
}
