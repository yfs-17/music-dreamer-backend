package com.music.list.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 新建 / 编辑歌单。
 * creatorNickname 由前端从当前登录用户带过来 —— 拆库后 list 服务读不到 auth 库，
 * 该字段只用于展示，丢失也不影响功能。
 */
@Data
public class PlaylistSaveDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "歌单标题不能为空")
    @Size(max = 150, message = "歌单标题最长 150 个字符")
    private String title;

    @Size(max = 255, message = "封面地址最长 255 个字符")
    private String coverUrl;

    @Size(max = 500, message = "歌单描述最长 500 个字符")
    private String description;

    /** 1 公开 0 私密，不传默认公开 */
    @Min(value = 0, message = "isPublic 取值不正确")
    @Max(value = 1, message = "isPublic 取值不正确")
    private Integer isPublic;

    @Size(max = 50, message = "昵称最长 50 个字符")
    private String creatorNickname;
}
