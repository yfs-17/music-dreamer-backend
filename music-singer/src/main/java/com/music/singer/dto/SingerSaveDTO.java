package com.music.singer.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 管理端新增 / 编辑歌手。
 * followCount、songCount 是系统维护的冗余统计，不接受前端设置。
 */
@Data
public class SingerSaveDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "歌手名不能为空")
    @Size(max = 100, message = "歌手名最长 100 个字符")
    private String singerName;

    /** 关联用户 ID，可为空 */
    private Long userId;

    @Size(max = 255, message = "头像地址最长 255 个字符")
    private String avatarUrl;

    @Size(max = 5000, message = "简介最长 5000 个字符")
    private String intro;

    @Size(max = 50, message = "地区最长 50 个字符")
    private String region;

    /** 1 正常 0 下架，不传默认正常 */
    @Min(value = 0, message = "状态取值不正确")
    @Max(value = 1, message = "状态取值不正确")
    private Integer status;
}
