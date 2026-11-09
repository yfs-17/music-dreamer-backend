package com.music.list.service;

import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.list.dto.PlaylistSaveDTO;
import com.music.list.dto.PlaylistSongAddDTO;
import com.music.list.vo.PlaylistDetailVO;
import com.music.list.vo.PlaylistSongVO;
import com.music.list.vo.PlaylistVO;

import java.util.List;

public interface PlaylistService {

    /** 歌单广场：只返回公开歌单 */
    PageResult<PlaylistVO> page(PageQuery query);

    /** 热门歌单（公开），按播放量倒序 */
    List<PlaylistVO> hot(int limit);

    /** 我创建的歌单，包含私密 */
    PageResult<PlaylistVO> mine(Long userId, PageQuery query);

    /** 歌单详情。私密歌单只有创建者本人可以查看 */
    PlaylistDetailVO detail(Long id, Long userId);

    PlaylistVO create(Long userId, PlaylistSaveDTO dto);

    PlaylistVO update(Long userId, Long id, PlaylistSaveDTO dto);

    /** 删除歌单（逻辑删除）并清理关联歌曲 */
    void delete(Long userId, Long id);

    PlaylistSongVO addSong(Long userId, Long playlistId, PlaylistSongAddDTO dto);

    void removeSong(Long userId, Long playlistId, Long songId);
}
