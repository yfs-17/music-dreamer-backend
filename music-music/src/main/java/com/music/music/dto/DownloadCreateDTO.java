package com.music.music.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/** 新增一条下载记录 */
@Data
public class DownloadCreateDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "歌曲ID不能为空")
    private Long songId;
}
