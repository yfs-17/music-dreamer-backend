package com.music.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class MessagePushDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 指定多个接收用户；非广播时与 userId 二选一，优先使用 userIds */
    private List<Long> userIds;

    /** 兼容旧调用：只推送给单个用户 */
    private Long userId;

    /** true 表示发给全体用户 */
    private Boolean broadcast;

    @NotBlank(message = "消息标题不能为空")
    @Size(max = 150, message = "标题最长 150 个字符")
    private String title;

    @Size(max = 5000, message = "消息内容最长 5000 个字符")
    private String content;

    @Min(value = 1, message = "消息类型取值不正确")
    @Max(value = 3, message = "消息类型取值不正确")
    private Integer type;
}
