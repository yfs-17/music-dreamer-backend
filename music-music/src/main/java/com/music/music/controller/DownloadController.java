package com.music.music.controller;

import com.music.common.constants.CommonConstants;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.R;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.music.dto.DownloadCreateDTO;
import com.music.music.service.DownloadService;
import com.music.music.vo.DownloadVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 我的下载。所有接口都要求登录，userId 只认网关校验 token 后写入的 X-User-Id。
 */
@RestController
@RequestMapping("/music/download")
@RequiredArgsConstructor
public class DownloadController {

    private final DownloadService downloadService;

    @GetMapping("/list")
    public R<PageResult<DownloadVO>> list(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            PageQuery query) {
        return R.ok(downloadService.page(requireUserId(userId), query));
    }

    /** 记录一次下载（同一首歌重复调用只刷新时间） */
    @PostMapping
    public R<DownloadVO> record(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @Valid @RequestBody DownloadCreateDTO dto) {
        return R.ok("已加入下载列表", downloadService.record(requireUserId(userId), dto));
    }

    /** 删除单条记录 */
    @DeleteMapping("/{songId}")
    public R<Void> remove(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @PathVariable Long songId) {
        downloadService.remove(requireUserId(userId), songId);
        return R.ok("已移除", null);
    }

    /** 清空当前用户的下载记录 */
    @DeleteMapping
    public R<Void> clear(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId) {
        downloadService.clear(requireUserId(userId));
        return R.ok("已清空", null);
    }

    private Long requireUserId(Long userId) {
        if (userId == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        return userId;
    }
}
