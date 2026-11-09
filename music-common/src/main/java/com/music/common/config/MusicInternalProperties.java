package com.music.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 服务间内部接口的共享密钥。
 * /internal/** 不对网关暴露，只允许携带该密钥的服务间调用。
 */
@Data
@ConfigurationProperties(prefix = "music.internal")
public class MusicInternalProperties {

    /**
     * 默认值仅供本地开发；生产环境必须通过 MUSIC_INTERNAL_TOKEN 覆盖。
     */
    private String token = "music-internal-dev-token";
}
