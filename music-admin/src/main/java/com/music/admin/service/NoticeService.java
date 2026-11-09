package com.music.admin.service;

import com.music.admin.dto.NoticeSaveDTO;
import com.music.admin.vo.NoticeVO;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;

public interface NoticeService {

    /** 已发布公告分页，供前台消息页展示 */
    PageResult<NoticeVO> pagePublished(PageQuery query);

    /** 已发布公告详情 */
    NoticeVO detailPublished(Long id);

    /** 管理端分页：包含草稿 */
    PageResult<NoticeVO> pageAll(PageQuery query);

    NoticeVO create(Long adminId, String adminName, NoticeSaveDTO dto);

    NoticeVO update(Long id, NoticeSaveDTO dto);

    /** 逻辑删除 */
    void delete(Long id);
}
