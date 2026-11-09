package com.music.admin.vo;

import com.music.admin.entity.Notice;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 对外返回的公告，字段与前端 types/message.ts 的 Notice 对齐。
 */
@Data
public class NoticeVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long adminId;
    private String adminName;
    private String title;
    private String content;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public static NoticeVO from(Notice notice) {
        if (notice == null) {
            return null;
        }
        NoticeVO vo = new NoticeVO();
        vo.setId(notice.getId());
        vo.setAdminId(notice.getAdminId());
        vo.setAdminName(notice.getAdminName());
        vo.setTitle(notice.getTitle());
        vo.setContent(notice.getContent());
        vo.setStatus(notice.getStatus());
        vo.setCreateTime(notice.getCreateTime());
        vo.setUpdateTime(notice.getUpdateTime());
        return vo;
    }
}
