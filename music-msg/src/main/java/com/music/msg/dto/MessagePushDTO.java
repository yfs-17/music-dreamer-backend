package com.music.msg.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 管理端推送消息给指定用户。
 * 广播需要遍历用户表，跨库不可行，当前只支持单用户推送。
 */
@Data
public class MessagePushDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "接收用户ID不能为空")
    private Long userId;

    @NotBlank(message = "消息标题不能为空")
    @Size(max = 150, message = "标题最长 150 个字符")
    private String title;

    @Size(max = 5000, message = "消息内容最长 5000 个字符")
    private String content;

    /** 1 系统通知 2 歌曲审核 3 互动消息，默认系统通知 */
    @Min(value = 1, message = "消息类型取值不正确")
    @Max(value = 3, message = "消息类型取值不正确")
    private Integer type;
}
