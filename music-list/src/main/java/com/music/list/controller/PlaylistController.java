package com.music.list.controller;

import com.music.common.constants.CommonConstants;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.R;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.list.dto.PlaylistSaveDTO;
import com.music.list.dto.PlaylistSongAddDTO;
import com.music.list.service.PlaylistService;
import com.music.list.vo.PlaylistDetailVO;
import com.music.list.vo.PlaylistSongVO;
import com.music.list.vo.PlaylistVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 歌单接口。网关 StripPrefix=1 后到达本服务是 /list/**。
 *
 * <p>公开读接口是 /list/page、/list/hot、/list/detail/{id}，
 * 网关白名单刻意按精确路径配置 —— 若写成 /api/list/**，/list/mine 也会被一起放行。
 */
@RestController
@RequestMapping("/list")
@RequiredArgsConstructor
public class PlaylistController {

    private final PlaylistService playlistService;

    @GetMapping("/page")
    public R<PageResult<PlaylistVO>> page(PageQuery query) {
        return R.ok(playlistService.page(query));
    }

    @GetMapping("/hot")
    public R<List<PlaylistVO>> hot(@RequestParam(defaultValue = "10") int limit) {
        return R.ok(playlistService.hot(limit));
    }

    @GetMapping("/detail/{id}")
    public R<PlaylistDetailVO> detail(
            @PathVariable Long id,
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId) {
        return R.ok(playlistService.detail(id, userId));
    }

    @GetMapping("/mine")
    public R<PageResult<PlaylistVO>> mine(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            PageQuery query) {
        return R.ok(playlistService.mine(requireUserId(userId), query));
    }

    @PostMapping
    public R<PlaylistVO> create(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @Valid @RequestBody PlaylistSaveDTO dto) {
        return R.ok("创建成功", playlistService.create(requireUserId(userId), dto));
    }

    @PutMapping("/{id}")
    public R<PlaylistVO> update(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @PathVariable Long id,
            @Valid @RequestBody PlaylistSaveDTO dto) {
        return R.ok("保存成功", playlistService.update(requireUserId(userId), id, dto));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @PathVariable Long id) {
        playlistService.delete(requireUserId(userId), id);
        return R.ok("已删除", null);
    }

    @PostMapping("/{id}/song")
    public R<PlaylistSongVO> addSong(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @PathVariable Long id,
            @Valid @RequestBody PlaylistSongAddDTO dto) {
        return R.ok("已添加到歌单", playlistService.addSong(requireUserId(userId), id, dto));
    }

    @DeleteMapping("/{id}/song/{songId}")
    public R<Void> removeSong(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @PathVariable Long id,
            @PathVariable Long songId) {
        playlistService.removeSong(requireUserId(userId), id, songId);
        return R.ok("已从歌单移除", null);
    }

    private Long requireUserId(Long userId) {
        if (userId == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        return userId;
    }
}
