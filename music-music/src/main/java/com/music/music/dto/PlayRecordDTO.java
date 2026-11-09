package com.music.music.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 上报一次收听记录。
 * 歌曲名、歌手名、封面由服务端按 songId 回填，前端不必传，避免被伪造。
 */
@Data
public class PlayRecordDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "歌曲ID不能为空")
    private Long songId;

    /** 本次收听时长（秒）。可选，前端未累计时可以不传 */
    @Min(value = 0, message = "收听时长不能为负数")
    @Max(value = 86400, message = "收听时长不合法")
    private Integer playDuration;
}
