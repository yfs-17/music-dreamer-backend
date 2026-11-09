package com.music.msg.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.msg.entity.Message;
import com.music.msg.mapper.MessageMapper;
import com.music.msg.service.MessageService;
import com.music.msg.vo.MessageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private static final int READ = 1;
    private static final int UNREAD = 0;

    private final MessageMapper messageMapper;

    @Override
    public PageResult<MessageVO> page(Long userId, Integer type, PageQuery query) {
        Page<Message> page = messageMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()),
                Wrappers.<Message>lambdaQuery()
                        .eq(Message::getUserId, userId)
                        .eq(type != null, Message::getType, type)
                        .orderByDesc(Message::getCreateTime)
                        .orderByDesc(Message::getId));
        return PageResult.of(page, MessageVO::from);
    }

    @Override
    public long unreadCount(Long userId) {
        return messageMapper.selectCount(Wrappers.<Message>lambdaQuery()
                .eq(Message::getUserId, userId)
                .eq(Message::getIsRead, UNREAD));
    }

    @Override
    public void markRead(Long userId, Long id) {
        int updated = messageMapper.update(null, Wrappers.<Message>lambdaUpdate()
                .eq(Message::getId, id)
                .eq(Message::getUserId, userId)
                .set(Message::getIsRead, READ));
        if (updated == 0) {
            // 消息不存在或不属于当前用户，不区分，避免探测别人的消息 ID
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "消息不存在");
        }
    }

    @Override
    public void markAllRead(Long userId) {
        messageMapper.update(null, Wrappers.<Message>lambdaUpdate()
                .eq(Message::getUserId, userId)
                .eq(Message::getIsRead, UNREAD)
                .set(Message::getIsRead, READ));
    }

    @Override
    public void delete(Long userId, Long id) {
        // t_message 没有逻辑删除列，但删除必须带 userId 条件，防止删到别人的消息
        int deleted = messageMapper.delete(Wrappers.<Message>lambdaQuery()
                .eq(Message::getId, id)
                .eq(Message::getUserId, userId));
        if (deleted == 0) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "消息不存在");
        }
    }
}
