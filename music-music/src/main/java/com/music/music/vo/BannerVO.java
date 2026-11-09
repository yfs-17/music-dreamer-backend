package com.music.music.vo;

import com.music.music.entity.Banner;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/** 首页推荐位 */
@Data
public class BannerVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String title;
    private String subtitle;
    private String imageUrl;
    /** 1歌曲 2歌单 3歌手 4专辑 */
    private Integer targetType;
    private Long targetId;
    private Integer sort;

    public static BannerVO from(Banner banner) {
        if (banner == null) {
            return null;
        }
        BannerVO vo = new BannerVO();
        vo.setId(banner.getId());
        vo.setTitle(banner.getTitle());
        vo.setSubtitle(banner.getSubtitle());
        vo.setImageUrl(banner.getImageUrl());
        vo.setTargetType(banner.getTargetType());
        vo.setTargetId(banner.getTargetId());
        vo.setSort(banner.getSort());
        return vo;
    }
}
