package com.music.singer.service;

import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.singer.dto.SingerSaveDTO;
import com.music.singer.vo.SingerVO;

public interface AdminSingerService {

    /** 管理端分页：包含下架歌手 */
    PageResult<SingerVO> page(PageQuery query);

    SingerVO create(SingerSaveDTO dto);

    SingerVO update(Long id, SingerSaveDTO dto);

    void updateStatus(Long id, Integer status);

    /** 同步作品数（绝对值），由 admin 在歌曲增删改后触发 */
    void updateSongCount(Long id, Integer count);

    /** 逻辑删除 */
    void delete(Long id);
}
