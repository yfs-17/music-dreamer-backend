package com.music.msg.controller;

import com.music.common.constants.CommonConstants;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.R;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.msg.service.MessageService;
import com.music.msg.vo.MessageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 消息接口，全部要求登录。公告不在这里 —— t_notice 在 music_admin_db，
 * 由 music-admin 提供公开读接口。
 */
@RestController
@RequestMapping("/msg")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @GetMapping("/list")
    public R<PageResult<MessageVO>> list(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @RequestParam(required = false) Integer type,
            PageQuery query) {
        return R.ok(messageService.page(requireUserId(userId), type, query));
    }

    @GetMapping("/unread/count")
    public R<Long> unreadCount(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId) {
        return R.ok(messageService.unreadCount(requireUserId(userId)));
    }

    @PutMapping("/{id}/read")
    public R<Void> markRead(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @PathVariable Long id) {
        messageService.markRead(requireUserId(userId), id);
        return R.ok();
    }

    @PutMapping("/read/all")
    public R<Void> markAllRead(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId) {
        messageService.markAllRead(requireUserId(userId));
        return R.ok("已全部标记为已读", null);
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @PathVariable Long id) {
        messageService.delete(requireUserId(userId), id);
        return R.ok("已删除", null);
    }

    private Long requireUserId(Long userId) {
        if (userId == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        return userId;
    }
}
