package com.music.like.controller;

import com.music.common.constants.CommonConstants;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.R;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.like.dto.LikeToggleDTO;
import com.music.like.service.LikeService;
import com.music.like.vo.LikeRecordVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 收藏接口，全部要求登录。
 */
@RestController
@RequestMapping("/like")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    /** 返回 { "liked": true/false }，前端据此直接切换按钮状态 */
    @PostMapping("/toggle")
    public R<Map<String, Boolean>> toggle(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @Valid @RequestBody LikeToggleDTO dto) {
        boolean liked = likeService.toggle(requireUserId(userId), dto);
        return R.ok(liked ? "已收藏" : "已取消收藏", Map.of("liked", liked));
    }

    @GetMapping("/list")
    public R<PageResult<LikeRecordVO>> list(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @RequestParam(required = false) Integer targetType,
            PageQuery query) {
        return R.ok(likeService.page(requireUserId(userId), targetType, query));
    }

    @GetMapping("/status")
    public R<Map<String, Boolean>> status(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @RequestParam Long targetId,
            @RequestParam Integer targetType) {
        boolean liked = likeService.status(requireUserId(userId), targetId, targetType);
        return R.ok(Map.of("liked", liked));
    }

    /**
     * 批量收藏状态：?targetIds=1,2,3&targetType=1
     * 返回 { "1": true, "2": false }，前端一次性渲染星标。
     */
    @GetMapping("/status/batch")
    public R<Map<Long, Boolean>> statusBatch(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @RequestParam List<Long> targetIds,
            @RequestParam(defaultValue = "1") Integer targetType) {
        return R.ok(likeService.statusBatch(requireUserId(userId), targetIds, targetType));
    }

    private Long requireUserId(Long userId) {
        if (userId == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        return userId;
    }
}
