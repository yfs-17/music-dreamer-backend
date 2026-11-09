package com.music.upload.enums;

import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import lombok.Getter;

import java.util.Locale;
import java.util.Set;

/**
 * 文件类型与各自的校验规则，对应 t_file.file_type。
 * 只信任扩展名白名单，不信任客户端传来的 Content-Type。
 */
@Getter
public enum FileType {

    AUDIO(1, "audio", 50L * 1024 * 1024, Set.of("mp3", "flac", "wav", "m4a", "aac", "ogg")),
    COVER(2, "cover", 5L * 1024 * 1024, Set.of("jpg", "jpeg", "png", "webp", "gif")),
    LYRIC(3, "lyric", 1024L * 1024, Set.of("lrc", "txt")),
    AVATAR(4, "avatar", 5L * 1024 * 1024, Set.of("jpg", "jpeg", "png", "webp"));

    private final int code;
    private final String dir;
    private final long maxSize;
    private final Set<String> extensions;

    FileType(int code, String dir, long maxSize, Set<String> extensions) {
        this.code = code;
        this.dir = dir;
        this.maxSize = maxSize;
        this.extensions = extensions;
    }

    public static FileType of(int code) {
        for (FileType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new BizException(ResultCode.PARAM_ERROR.getCode(), "不支持的文件类型");
    }

    public String contentType(String extension) {
        return switch (extension.toLowerCase(Locale.ROOT)) {
            case "mp3" -> "audio/mpeg";
            case "flac" -> "audio/flac";
            case "wav" -> "audio/wav";
            case "m4a" -> "audio/mp4";
            case "aac" -> "audio/aac";
            case "ogg" -> "audio/ogg";
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "webp" -> "image/webp";
            case "gif" -> "image/gif";
            case "lrc", "txt" -> "text/plain; charset=utf-8";
            default -> "application/octet-stream";
        };
    }

    public String maxSizeText() {
        return (maxSize / 1024 / 1024) + "MB";
    }
}
