package com.music.music.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 首页推荐位（轮播）。
 *
 * <p>targetType 指向推荐内容：1歌曲 2歌单 3歌手 4专辑，
 * 前端根据类型跳转到对应页面或直接播放歌曲。
 */
@Data
@TableName("t_banner")
public class Banner implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String subtitle;

    /** 推荐图地址 */
    private String imageUrl;

    /** 1歌曲 2歌单 3歌手 4专辑 */
    private Integer targetType;

    private Long targetId;

    /** 越小越靠前 */
    private Integer sort;

    /** 1展示 0隐藏 */
    private Integer status;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;
}
