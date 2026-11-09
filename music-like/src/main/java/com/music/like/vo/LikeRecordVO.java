package com.music.like.vo;

import com.music.like.entity.UserLike;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 收藏记录，字段与前端 types/music.ts 的 LikeRecord 对齐。
 */
@Data
public class LikeRecordVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;
    private Long targetId;
    private Integer targetType;
    private String targetName;
    private String targetCover;
    private LocalDateTime createTime;

    public static LikeRecordVO from(UserLike like) {
        if (like == null) {
            return null;
        }
        LikeRecordVO vo = new LikeRecordVO();
        vo.setId(like.getId());
        vo.setUserId(like.getUserId());
        vo.setTargetId(like.getTargetId());
        vo.setTargetType(like.getTargetType());
        vo.setTargetName(like.getTargetName());
        vo.setTargetCover(like.getTargetCover());
        vo.setCreateTime(like.getCreateTime());
        return vo;
    }
}
