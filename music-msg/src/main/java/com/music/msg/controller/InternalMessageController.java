package com.music.msg.controller;

import com.music.common.core.R;
import com.music.msg.dto.MessageBatchPushDTO;
import com.music.msg.dto.MessagePushDTO;
import com.music.msg.entity.Message;
import com.music.msg.mapper.MessageMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端消息推送，仅供 music-admin 服务间调用。
 */
@RestController
@RequestMapping("/internal/message")
@RequiredArgsConstructor
public class InternalMessageController {

    private static final int TYPE_SYSTEM = 1;
    private static final int UNREAD = 0;

    private final MessageMapper messageMapper;

    /** 看板用：站内消息总数 */
    @GetMapping("/count")
    public R<Long> count() {
        return R.ok(messageMapper.selectCount(null));
    }

    @PostMapping("/push")
    public R<Void> push(@Valid @RequestBody MessagePushDTO dto) {
        Message message = new Message();
        message.setUserId(dto.getUserId());
        message.setTitle(dto.getTitle());
        message.setContent(dto.getContent());
        message.setType(dto.getType() == null ? TYPE_SYSTEM : dto.getType());
        message.setIsRead(UNREAD);
        messageMapper.insert(message);
        return R.ok("推送成功", null);
    }

    @PostMapping("/push-batch")
    public R<Integer> pushBatch(@Valid @RequestBody MessageBatchPushDTO dto) {
        int type = dto.getType() == null ? TYPE_SYSTEM : dto.getType();
        int sent = 0;
        for (Long userId : dto.getUserIds().stream().distinct().toList()) {
            Message message = new Message();
            message.setUserId(userId);
            message.setTitle(dto.getTitle());
            message.setContent(dto.getContent());
            message.setType(type);
            message.setIsRead(UNREAD);
            messageMapper.insert(message);
            sent++;
        }
        return R.ok("广播成功", sent);
    }
}
