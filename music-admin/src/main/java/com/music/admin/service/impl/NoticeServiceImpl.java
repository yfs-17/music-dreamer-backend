package com.music.admin.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.admin.dto.NoticeSaveDTO;
import com.music.admin.entity.Notice;
import com.music.admin.mapper.NoticeMapper;
import com.music.admin.service.NoticeService;
import com.music.admin.vo.NoticeVO;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NoticeServiceImpl implements NoticeService {

    private static final int PUBLISHED = 1;

    private final NoticeMapper noticeMapper;

    @Override
    public PageResult<NoticeVO> pagePublished(PageQuery query) {
        String kw = StrUtil.trimToNull(query.getKeyword());
        Page<Notice> page = noticeMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()),
                Wrappers.<Notice>lambdaQuery()
                        .eq(Notice::getStatus, PUBLISHED)
                        .and(kw != null, w -> w
                                .like(Notice::getTitle, kw)
                                .or().like(Notice::getContent, kw))
                        .orderByDesc(Notice::getCreateTime)
                        .orderByDesc(Notice::getId));
        return PageResult.of(page, NoticeVO::from);
    }

    @Override
    public NoticeVO detailPublished(Long id) {
        Notice notice = noticeMapper.selectById(id);
        // 草稿不对外暴露，统一按“公告不存在”处理
        if (notice == null || !Integer.valueOf(PUBLISHED).equals(notice.getStatus())) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "公告不存在");
        }
        return NoticeVO.from(notice);
    }

    @Override
    public PageResult<NoticeVO> pageAll(PageQuery query) {
        String kw = StrUtil.trimToNull(query.getKeyword());
        Page<Notice> page = noticeMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()),
                Wrappers.<Notice>lambdaQuery()
                        .and(kw != null, w -> w
                                .like(Notice::getTitle, kw)
                                .or().like(Notice::getContent, kw))
                        .orderByDesc(Notice::getCreateTime)
                        .orderByDesc(Notice::getId));
        return PageResult.of(page, NoticeVO::from);
    }

    @Override
    public NoticeVO create(Long adminId, String adminName, NoticeSaveDTO dto) {
        Notice notice = new Notice();
        notice.setAdminId(adminId);
        notice.setAdminName(StrUtil.trimToNull(adminName));
        notice.setTitle(StrUtil.trim(dto.getTitle()));
        notice.setContent(dto.getContent());
        notice.setStatus(dto.getStatus() == null ? PUBLISHED : dto.getStatus());
        noticeMapper.insert(notice);
        // create_time / update_time 由数据库默认值填充
        return NoticeVO.from(noticeMapper.selectById(notice.getId()));
    }

    @Override
    public NoticeVO update(Long id, NoticeSaveDTO dto) {
        requireNotice(id);
        noticeMapper.update(null, Wrappers.<Notice>lambdaUpdate()
                .eq(Notice::getId, id)
                .set(Notice::getTitle, StrUtil.trim(dto.getTitle()))
                .set(Notice::getContent, dto.getContent())
                .set(dto.getStatus() != null, Notice::getStatus, dto.getStatus()));
        return NoticeVO.from(noticeMapper.selectById(id));
    }

    @Override
    public void delete(Long id) {
        requireNotice(id);
        noticeMapper.deleteById(id);
    }

    private Notice requireNotice(Long id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "公告不存在");
        }
        return notice;
    }
}
