package com.music.music.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 下载记录表。
 *
 * <p>音频文件本身不经过后端存储，这里只记录用户下载过哪首歌以及展示所需的快照字段，
 * 便于「我的下载」在歌曲被下架后仍能看到历史记录。
 */
@Data
@TableName("t_download")
public class Download implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID（逻辑关联认证库） */
    private Long userId;

    /** 歌曲ID */
    private Long songId;

    /** 歌曲名（冗余） */
    private String songName;

    /** 歌手名（冗余） */
    private String singerName;

    /** 封面（冗余） */
    private String coverUrl;

    /** 音频地址（冗余） */
    private String audioUrl;

    /** 时长（秒） */
    private Integer duration;

    private LocalDateTime createTime;
}
