package com.music.music.service;

import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.music.dto.SongSaveDTO;
import com.music.music.vo.SongVO;

public interface AdminSongService {

    /** 管理端分页：包含下架歌曲 */
    PageResult<SongVO> page(PageQuery query);

    SongVO create(SongSaveDTO dto);

    SongVO update(Long id, SongSaveDTO dto);

    /** 上架 / 下架 */
    void updateStatus(Long id, Integer status);

    /** 逻辑删除 */
    void delete(Long id);
}
