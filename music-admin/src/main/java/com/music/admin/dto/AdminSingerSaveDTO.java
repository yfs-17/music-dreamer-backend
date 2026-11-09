package com.music.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/** 与 music-singer 的 SingerSaveDTO 保持一致 */
@Data
public class AdminSingerSaveDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "歌手名不能为空")
    @Size(max = 100, message = "歌手名最长 100 个字符")
    private String singerName;

    private Long userId;

    @Size(max = 255, message = "头像地址最长 255 个字符")
    private String avatarUrl;

    @Size(max = 5000, message = "简介最长 5000 个字符")
    private String intro;

    @Size(max = 50, message = "地区最长 50 个字符")
    private String region;

    @Min(value = 0, message = "状态取值不正确")
    @Max(value = 1, message = "状态取值不正确")
    private Integer status;
}
