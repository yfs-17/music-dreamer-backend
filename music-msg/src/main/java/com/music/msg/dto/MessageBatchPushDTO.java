package com.music.msg.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 批量推送（admin 广播时先把用户 ID 从 auth 服务取来，再调用这里）。
 */
@Data
public class MessageBatchPushDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotEmpty(message = "接收用户列表不能为空")
    @Size(max = 10000, message = "单次广播最多 10000 个用户")
    private List<Long> userIds;

    @NotBlank(message = "消息标题不能为空")
    @Size(max = 150, message = "标题最长 150 个字符")
    private String title;

    @Size(max = 5000, message = "消息内容最长 5000 个字符")
    private String content;

    @Min(value = 1, message = "消息类型取值不正确")
    @Max(value = 3, message = "消息类型取值不正确")
    private Integer type;
}
