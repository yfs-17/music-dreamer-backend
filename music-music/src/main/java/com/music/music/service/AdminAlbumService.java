package com.music.music.service;

import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.music.dto.AlbumSaveDTO;
import com.music.music.vo.AlbumVO;

import java.util.List;

/**
 * 管理端专辑维护。
 */
public interface AdminAlbumService {

    /** 管理端分页，支持按专辑名 / 歌手名搜索 */
    PageResult<AlbumVO> page(PageQuery query);

    /** 下拉框选项：全部专辑，按专辑名排序 */
    List<AlbumVO> options();

    AlbumVO create(AlbumSaveDTO dto);

    AlbumVO update(Long id, AlbumSaveDTO dto);

    /** 逻辑删除，并解除歌曲与专辑的关联 */
    void delete(Long id);
}
