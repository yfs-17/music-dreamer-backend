package com.music.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/** 与 music-music 的 AlbumSaveDTO 保持一致，转发前先在 admin 层做一次校验 */
@Data
public class AdminAlbumSaveDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "专辑名不能为空")
    @Size(max = 150, message = "专辑名最长 150 个字符")
    private String albumName;

    @NotNull(message = "歌手ID不能为空")
    private Long singerId;

    @Size(max = 100, message = "歌手名最长 100 个字符")
    private String singerName;

    @Size(max = 255, message = "封面地址最长 255 个字符")
    private String coverUrl;

    private String intro;

    /** 发行日期，ISO 格式 yyyy-MM-dd */
    private LocalDate releaseDate;
}
