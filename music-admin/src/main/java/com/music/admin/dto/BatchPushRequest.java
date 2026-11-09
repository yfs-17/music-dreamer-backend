package com.music.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** 转发给 music-msg /internal/message/push-batch 的请求体 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchPushRequest {

    private List<Long> userIds;
    private String title;
    private String content;
    private Integer type;
}
