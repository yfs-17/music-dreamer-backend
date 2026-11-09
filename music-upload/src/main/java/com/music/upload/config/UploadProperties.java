package com.music.upload.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "music.upload")
public class UploadProperties {

    /** oss | local。local 用于没有外网或未配置密钥时开发 */
    private String storageType = "oss";

    /** local 模式的文件根目录 */
    private String localDir = "./uploads";

    /** local 模式返回给前端的访问前缀（经网关） */
    private String publicBaseUrl = "/api/upload/files";

    /** 对象键前缀，最终形如 music/audio/2026/10/22/uuid.mp3 */
    private String objectPrefix = "music/";
}
