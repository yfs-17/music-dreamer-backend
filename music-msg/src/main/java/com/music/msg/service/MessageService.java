package com.music.msg.service;

import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.msg.vo.MessageVO;

public interface MessageService {

    /** 当前用户的消息，type 为空时返回全部类型 */
    PageResult<MessageVO> page(Long userId, Integer type, PageQuery query);

    /** 未读消息数 */
    long unreadCount(Long userId);

    /** 标记单条已读。消息不存在或不属于当前用户时抛 NOT_FOUND */
    void markRead(Long userId, Long id);

    /** 当前用户的全部消息标记已读 */
    void markAllRead(Long userId);

    /** 删除单条消息。消息不存在或不属于当前用户时抛 NOT_FOUND */
    void delete(Long userId, Long id);
}
